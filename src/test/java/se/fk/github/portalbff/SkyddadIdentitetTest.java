package se.fk.github.portalbff;

import com.github.tomakehurst.wiremock.client.MappingBuilder;
import com.github.tomakehurst.wiremock.http.Fault;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;

// PBFF-FR-07: every task the BFF returns carries skyddadIdentitet. The individer come from the
// handläggning (OUL doesn't send them) and are checked in service-sid.
@QuarkusTest
@QuarkusTestResource(WireMockTestResource.class)
class SkyddadIdentitetTest
{
   private static final String SID_PATH = "/sid/status";
   private static final String TYP_ID = "c5f2e2b4-9143-4160-8f4b-30c172f0ac05";
   private static final String SID_PNR = "19900101-4444";
   private static final String VANLIGT_PNR = "19900101-1111";

   private static final String H_SID = "11111111-1111-1111-1111-111111111111";
   private static final String H_VANLIG = "22222222-2222-2222-2222-222222222222";
   private static final String H_UTAN_INDIVID = "33333333-3333-3333-3333-333333333333";

   private static String uppgift(String uppgiftId, String handlaggningId)
   {
      return """
            {"uppgift_id": "%s", "handlaggning_id": "%s", "status": "Ny"}
            """.formatted(uppgiftId, handlaggningId);
   }

   private static String uppgiftList(String... uppgifter)
   {
      return "{\"operativa_uppgifter\": [" + String.join(",", uppgifter) + "], \"borttagna_pga_behorighet\": 0}";
   }

   private static void stubOul(MappingBuilder mapping, String body)
   {
      WireMockTestResource.getServer().stubFor(mapping
            .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody(body)));
   }

   private static void stubHandlaggning(String handlaggningId, String... pnr)
   {
      StringBuilder roller = new StringBuilder();
      for (String p : pnr)
      {
         if (!roller.isEmpty())
         {
            roller.append(',');
         }
         roller.append(
               """
                     {"id": "%s", "individ": {"typId": "%s", "varde": "%s"}, "yrkandeRollId": "SOKANDE", "avserYrkande": "81234d56-7890-4abc-1234-56789abcdef0"}
                     """
                     .formatted(java.util.UUID.randomUUID(), TYP_ID, p));
      }
      stubOul(get(urlPathEqualTo("/handlaggning/" + handlaggningId)), """
            {
              "handlaggning": {
                "id": "%s",
                "version": 1,
                "yrkande": {
                  "id": "81234d56-7890-4abc-1234-56789abcdef0",
                  "version": 1,
                  "ingangtypId": "f35c574d-e2a3-42ac-9ccb-835a24e692fe",
                  "yrkandedatum": "2026-01-22T13:30:11.155427+01:00",
                  "yrkandestatus": "e27da561-a8db-4513-8272-ef652b097b16",
                  "yrkandeFrom": "2025-01-10T16:15:50Z",
                  "yrkandeTom": "2025-01-10T16:15:50Z",
                  "avsikt": "e75cf13e-6164-488f-b4c6-f7d1e12c0a57",
                  "rollerIYrkande": [%s],
                  "sakfragorStallningstaganden": [],
                  "beslut": []
                },
                "handlaggningIdTyp": "e7f3c5a2-1234-4abc-9876-56789abcdef0",
                "handlaggningspecifikationId": "71234567-89ab-4cde-9012-3456789abcde",
                "skapadTS": "2026-01-22T13:31:00.874268300+01:00",
                "avslutadTS": null
              }
            }
            """.formatted(handlaggningId, roller));
   }

   private static void stubSid(String pnr, boolean sid)
   {
      WireMockTestResource.getServer().stubFor(post(urlPathEqualTo(SID_PATH))
            .withRequestBody(matchingJsonPath("$.individer[*].varde",
                  com.github.tomakehurst.wiremock.client.WireMock.equalTo(pnr)))
            .willReturn(aResponse()
                  .withHeader("Content-Type", "application/json")
                  .withBody("{\"sid\": " + sid + "}")));
   }

   @BeforeEach
   void setUp()
   {
      WireMockTestResource.getServer().resetAll();
      stubHandlaggning(H_SID, SID_PNR);
      stubHandlaggning(H_VANLIG, VANLIGT_PNR);
      stubHandlaggning(H_UTAN_INDIVID);
      stubSid(VANLIGT_PNR, false);
      stubSid(SID_PNR, true);
   }

   @Test
   void getTasks_marksOnlyTasksWithSidIndivid()
   {
      stubOul(get(urlPathEqualTo("/uppgifter/handlaggare")), uppgiftList(
            uppgift("sid", H_SID),
            uppgift("vanlig", H_VANLIG),
            uppgift("utan-individ", H_UTAN_INDIVID)));

      given()
            .contentType(ContentType.JSON)
            .body("{\"typId\": \"type-1\", \"varde\": \"value-1\"}")
            .when()
            .post("/tasks")
            .then()
            .statusCode(200)
            .body("operativa_uppgifter[0].skyddadIdentitet", equalTo(true))
            .body("operativa_uppgifter[1].skyddadIdentitet", equalTo(false))
            .body("operativa_uppgifter[2].skyddadIdentitet", equalTo(false));

      // PBFF-FR-07.2: a handläggning without individer needs no SID lookup.
      WireMockTestResource.getServer().verify(2, postRequestedFor(urlPathEqualTo(SID_PATH)));
   }

   // "Any individ has SID" is decided by service-sid; the BFF must send all individer in one call.
   @Test
   void getTasks_sendsAllIndividerOfTheHandlaggningInOneSidCall()
   {
      String blandad = "44444444-4444-4444-4444-444444444444";
      stubHandlaggning(blandad, VANLIGT_PNR, SID_PNR);
      stubOul(get(urlPathEqualTo("/uppgifter/handlaggare")), uppgiftList(uppgift("blandad", blandad)));

      given()
            .contentType(ContentType.JSON)
            .body("{\"typId\": \"type-1\", \"varde\": \"value-1\"}")
            .when()
            .post("/tasks")
            .then()
            .statusCode(200)
            .body("operativa_uppgifter[0].skyddadIdentitet", equalTo(true));

      WireMockTestResource.getServer().verify(1, postRequestedFor(urlPathEqualTo(SID_PATH))
            .withRequestBody(matchingJsonPath("$.individer.length()",
                  com.github.tomakehurst.wiremock.client.WireMock.equalTo("2"))));
   }

   @Test
   void getTeamTasks_marksSidTask_andLooksUpEachHandlaggningOnce()
   {
      stubOul(get(urlPathEqualTo("/uppgifter/team")), uppgiftList(
            uppgift("vanlig", H_VANLIG),
            uppgift("sid-1", H_SID),
            uppgift("sid-2", H_SID)));

      given()
            .when()
            .get("/tasks/team")
            .then()
            .statusCode(200)
            .body("operativa_uppgifter[0].skyddadIdentitet", equalTo(false))
            .body("operativa_uppgifter[1].skyddadIdentitet", equalTo(true))
            .body("operativa_uppgifter[2].skyddadIdentitet", equalTo(true));

      WireMockTestResource.getServer().verify(1, getRequestedFor(urlPathEqualTo("/handlaggning/" + H_SID)));
   }

   @Test
   void searchTasks_marksSidTask()
   {
      stubOul(post(urlPathEqualTo("/uppgifter/individ/unassignable")), uppgiftList(uppgift("sid", H_SID)));

      given()
            .contentType(ContentType.JSON)
            .body("{\"personnummer\": \"" + SID_PNR + "\"}")
            .when()
            .post("/tasks/search")
            .then()
            .statusCode(200)
            .body("operativa_uppgifter[0].skyddadIdentitet", equalTo(true));
   }

   @Test
   void getNextTask_marksSidTask()
   {
      stubOul(post(urlPathEqualTo("/uppgifter/handlaggare")), "{\"operativ_uppgift\": " + uppgift("sid", H_SID) + "}");

      given()
            .contentType(ContentType.JSON)
            .body("{\"typId\": \"type-1\", \"varde\": \"value-1\"}")
            .when()
            .post("/tasks/getNext")
            .then()
            .statusCode(200)
            .body("uppgift.skyddadIdentitet", equalTo(true));
   }

   @Test
   void reassignTask_marksTaskWithoutSidAsFalse()
   {
      stubOul(post(urlPathEqualTo("/uppgifter/vanlig/handlaggare")),
            "{\"operativ_uppgift\": " + uppgift("vanlig", H_VANLIG) + "}");

      given()
            .contentType(ContentType.JSON)
            .when()
            .post("/tasks/vanlig/reassign")
            .then()
            .statusCode(200)
            .body("uppgift.skyddadIdentitet", equalTo(false));
   }

   // PBFF-FR-07.3: when the status can't be determined, the task is marked as SID (the safe side).
   @Test
   void getTasks_marksTaskAsSid_whenSidServiceIsUnavailable()
   {
      WireMockTestResource.getServer().stubFor(post(urlPathEqualTo(SID_PATH))
            .atPriority(1)
            .willReturn(aResponse().withStatus(503)));
      stubOul(get(urlPathEqualTo("/uppgifter/handlaggare")), uppgiftList(uppgift("vanlig", H_VANLIG)));

      given()
            .contentType(ContentType.JSON)
            .body("{\"typId\": \"type-1\", \"varde\": \"value-1\"}")
            .when()
            .post("/tasks")
            .then()
            .statusCode(200)
            .body("operativa_uppgifter[0].skyddadIdentitet", equalTo(true));
   }

   @Test
   void getTasks_marksTaskAsSid_whenSidServiceIsUnreachable()
   {
      WireMockTestResource.getServer().stubFor(post(urlPathEqualTo(SID_PATH))
            .atPriority(1)
            .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));
      stubOul(get(urlPathEqualTo("/uppgifter/team")), uppgiftList(uppgift("vanlig", H_VANLIG)));

      given()
            .when()
            .get("/tasks/team")
            .then()
            .statusCode(200)
            .body("operativa_uppgifter[0].skyddadIdentitet", equalTo(true));
   }

   @Test
   void getTasks_marksTaskAsSid_whenHandlaggningCannotBeRead()
   {
      String saknas = "55555555-5555-5555-5555-555555555555";
      WireMockTestResource.getServer().stubFor(get(urlPathEqualTo("/handlaggning/" + saknas))
            .willReturn(aResponse().withStatus(404)));
      stubOul(get(urlPathEqualTo("/uppgifter/handlaggare")), uppgiftList(
            uppgift("saknas", saknas),
            uppgift("ogiltigt-id", "inte-ett-uuid")));

      given()
            .contentType(ContentType.JSON)
            .body("{\"typId\": \"type-1\", \"varde\": \"value-1\"}")
            .when()
            .post("/tasks")
            .then()
            .statusCode(200)
            .body("operativa_uppgifter[0].skyddadIdentitet", equalTo(true))
            .body("operativa_uppgifter[1].skyddadIdentitet", equalTo(true));
   }

   @Test
   void getTasks_marksTaskAsSid_whenHandlaggningIdIsMissing()
   {
      stubOul(get(urlPathEqualTo("/uppgifter/handlaggare")),
            uppgiftList("{\"uppgift_id\": \"utan-id\", \"handlaggning_id\": null, \"status\": \"Ny\"}"));

      given()
            .contentType(ContentType.JSON)
            .body("{\"typId\": \"type-1\", \"varde\": \"value-1\"}")
            .when()
            .post("/tasks")
            .then()
            .statusCode(200)
            .body("operativa_uppgifter[0].skyddadIdentitet", equalTo(true));

      WireMockTestResource.getServer().verify(0, getRequestedFor(urlPathMatching("/handlaggning/.*")));
   }

   // The adapters' clients have no timeouts: a hanging service must not hang the endpoint
   // (portal.sid.timeout is 0.5 s in tests).
   @Test
   void getTasks_marksTaskAsSid_whenSidServiceHangs()
   {
      WireMockTestResource.getServer().stubFor(post(urlPathEqualTo(SID_PATH))
            .atPriority(1)
            .willReturn(aResponse()
                  .withFixedDelay(3000)
                  .withHeader("Content-Type", "application/json")
                  .withBody("{\"sid\": false}")));
      stubOul(get(urlPathEqualTo("/uppgifter/handlaggare")), uppgiftList(uppgift("vanlig", H_VANLIG)));

      given()
            .contentType(ContentType.JSON)
            .body("{\"typId\": \"type-1\", \"varde\": \"value-1\"}")
            .when()
            .post("/tasks")
            .then()
            .statusCode(200)
            .time(lessThan(2500L))
            .body("operativa_uppgifter[0].skyddadIdentitet", equalTo(true));
   }
}
