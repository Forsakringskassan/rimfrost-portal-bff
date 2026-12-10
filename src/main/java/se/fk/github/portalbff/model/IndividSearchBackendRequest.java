package se.fk.github.portalbff.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// Body for OUL POST /uppgifter/individ/unassignable (oul-openapi 3.0.0):
// { "individ": { "typId": ..., "varde": ... }, "statuses": [...] }. The personnummer goes in the
// body so it stays out of URLs and access logs; never log this object.
public class IndividSearchBackendRequest
{
   @JsonProperty("individ")
   public Idtyp individ;

   @JsonProperty("statuses")
   public List<String> statuses;

   public IndividSearchBackendRequest()
   {
   }

   public IndividSearchBackendRequest(Idtyp individ, List<String> statuses)
   {
      this.individ = individ;
      this.statuses = statuses;
   }
}
