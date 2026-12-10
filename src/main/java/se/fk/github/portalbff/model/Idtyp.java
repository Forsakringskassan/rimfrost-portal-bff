package se.fk.github.portalbff.model;

import com.fasterxml.jackson.annotation.JsonProperty;

// Identity in OUL's contract: component Idtyp { typId, varde } in oul-openapi 3.0.0.
public class Idtyp
{
   @JsonProperty("typId")
   public String typId;

   @JsonProperty("varde")
   public String varde;

   public Idtyp()
   {
   }

   public Idtyp(String typId, String varde)
   {
      this.typId = typId;
      this.varde = varde;
   }
}
