package se.fk.github.portalbff;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

// PBFF-FR-04.4: refused connection and unknown host give 502 too (no WireMock: OUL is simply not there).
@QuarkusTest
@TestProfile(OulRefusedConnectionTest.NoOul.class)
class OulRefusedConnectionTest
{
   public static class NoOul implements QuarkusTestProfile
   {
      @Override
      public Map<String, String> getConfigOverrides()
      {
         // Port 1 is never listened on; the search goes to the same unreachable host.
         return Map.of("quarkus.rest-client.oul.url", "http://localhost:1");
      }
   }

   @Test
   void searchTasks_returns502_whenOulRefusesConnection()
   {
      given()
            .contentType(ContentType.JSON)
            .body("{\"personnummer\": \"19900101-9999\"}")
            .when()
            .post("/tasks/search")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream unavailable"));
   }
}
