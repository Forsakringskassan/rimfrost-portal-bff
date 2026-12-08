package se.fk.github.portalbff;

import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.http.Fault;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.stream.Stream;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// PBFF-FR-04.2 / FKPOC-1567: a broken connection to OUL gives 502 "Upstream unavailable", however
// the failure surfaces. Before the fix, fk-logging's response filter turned these into a
// NullPointerException and a 500.
@QuarkusTest
@QuarkusTestResource(WireMockTestResource.class)
class OulUnreachableTest
{
   private static final String PERSONNUMMER = "19900101-9999";

   private final List<String> logLines = new CopyOnWriteArrayList<>();
   // Root logger, so a personnummer leaking from the REST client, Vert.x or fk-logging is caught too.
   private final Logger rootLogger = Logger.getLogger("");
   private final Handler capture = new Handler()
   {
      @Override
      public void publish(LogRecord r)
      {
         StringBuilder line = new StringBuilder(String.valueOf(r.getMessage()));
         if (r.getParameters() != null)
         {
            for (Object p : r.getParameters())
            {
               line.append(' ').append(p);
            }
         }
         for (Throwable t = r.getThrown(); t != null; t = t.getCause())
         {
            line.append(' ').append(t);
         }
         logLines.add(line.toString());
      }

      @Override
      public void flush()
      {
      }

      @Override
      public void close()
      {
      }
   };

   @BeforeEach
   void setUp()
   {
      WireMockTestResource.getServer().resetAll();
      logLines.clear();
      rootLogger.addHandler(capture);
   }

   @AfterEach
   void tearDown()
   {
      rootLogger.removeHandler(capture);
   }

   static Stream<ResponseDefinitionBuilder> brokenConnections()
   {
      return Stream.of(
            aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER),
            aResponse().withFault(Fault.EMPTY_RESPONSE),
            aResponse().withFault(Fault.RANDOM_DATA_THEN_CLOSE),
            aResponse().withFault(Fault.MALFORMED_RESPONSE_CHUNK),
            // Longer than the 1 s read timeout in the test config.
            aResponse().withFixedDelay(1500).withHeader("Content-Type", "application/json").withBody("{}"),
            // An empty 200 is not a valid OUL answer either.
            aResponse().withStatus(200).withHeader("Content-Type", "application/json"));
   }

   @ParameterizedTest
   @MethodSource("brokenConnections")
   void searchTasks_returns502_andLogsNoPersonnummer_whenOulConnectionBreaks(ResponseDefinitionBuilder response)
   {
      WireMockTestResource.getServer().stubFor(post(urlPathEqualTo("/uppgifter/individ/unassignable"))
            .willReturn(response));

      given()
            .contentType(ContentType.JSON)
            .body("{\"personnummer\": \"" + PERSONNUMMER + "\"}")
            .when()
            .post("/tasks/search")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream unavailable"));

      assertTrue(logLines.stream().anyMatch(l -> l.contains("OUL unreachable")), logLines::toString);
      // PBFF-NFR-02.2: neither format of the personnummer may reach the log.
      assertFalse(logLines.stream().anyMatch(l -> l.contains("9999")), logLines::toString);
   }

   @Test
   void getTasks_returns502_whenOulConnectionBreaks()
   {
      WireMockTestResource.getServer().stubFor(get(urlPathEqualTo("/uppgifter/handlaggare"))
            .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

      given()
            .contentType(ContentType.JSON)
            .body("{\"typId\": \"type-1\", \"varde\": \"value-1\"}")
            .when()
            .post("/tasks")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream unavailable"));
   }

   @Test
   void getNextTask_returns502_whenOulConnectionBreaks()
   {
      WireMockTestResource.getServer().stubFor(post(urlPathEqualTo("/uppgifter/handlaggare"))
            .willReturn(aResponse().withFault(Fault.EMPTY_RESPONSE)));

      given()
            .contentType(ContentType.JSON)
            .body("{\"typId\": \"type-1\", \"varde\": \"value-1\"}")
            .when()
            .post("/tasks/getNext")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream unavailable"));
   }

   @Test
   void unassignTask_returns502_whenOulConnectionBreaks()
   {
      WireMockTestResource.getServer().stubFor(delete(urlPathEqualTo("/uppgifter/uppgift-1/handlaggare"))
            .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

      given()
            .contentType(ContentType.JSON)
            .when()
            .post("/tasks/uppgift-1/unassign")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream unavailable"));
   }

   @Test
   void getTeamTasks_returns502_whenOulConnectionBreaks()
   {
      WireMockTestResource.getServer().stubFor(get(urlPathEqualTo("/uppgifter/team"))
            .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

      given()
            .when()
            .get("/tasks/team")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream unavailable"));
   }

   @Test
   void reassignTask_returns502_whenOulConnectionBreaks()
   {
      WireMockTestResource.getServer().stubFor(post(urlPathEqualTo("/uppgifter/uppgift-1/handlaggare"))
            .willReturn(aResponse().withFault(Fault.EMPTY_RESPONSE)));

      given()
            .contentType(ContentType.JSON)
            .when()
            .post("/tasks/uppgift-1/reassign")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream unavailable"));
   }
}
