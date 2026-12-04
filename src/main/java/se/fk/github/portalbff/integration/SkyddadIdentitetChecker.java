package se.fk.github.portalbff.integration;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.fk.github.portalbff.model.OperativUppgift;
import se.fk.rimfrost.framework.handlaggning.adapter.HandlaggningAdapter;
import se.fk.rimfrost.framework.handlaggning.exception.HandlaggningException;
import se.fk.rimfrost.framework.sid.adapter.SidAdapter;
import se.fk.rimfrost.framework.sid.exception.SidException;
import se.fk.rimfrost.framework.sid.model.Idtyp;
import se.fk.rimfrost.framework.sid.model.ImmutableIdtyp;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Decides whether a task concerns an individ with skyddad identitet (PBFF-FR-07). OUL doesn't send
 * the task's individer, so they are read from the handläggning and then checked in service-sid —
 * the same way OUL's own SID check does it. The result only drives the portal's SID marking; OUL
 * still owns who may see and be assigned a task.
 */
@ApplicationScoped
public class SkyddadIdentitetChecker
{
   private static final Logger LOGGER = LoggerFactory.getLogger(SkyddadIdentitetChecker.class);

   @Inject
   HandlaggningAdapter handlaggningAdapter;

   @Inject
   SidAdapter sidAdapter;

   /**
    * Sets {@code skyddadIdentitet} on each task. Tasks in the same handläggning share the answer,
    * so each handläggning is looked up once per call.
    */
   public void markSkyddadIdentitet(List<OperativUppgift> uppgifter)
   {
      Map<String, Boolean> perHandlaggning = new HashMap<>();
      for (OperativUppgift uppgift : uppgifter)
      {
         if (uppgift != null)
         {
            uppgift.skyddadIdentitet = perHandlaggning.computeIfAbsent(String.valueOf(uppgift.handlaggningId),
                  id -> isSkyddadIdentitet(uppgift));
         }
      }
   }

   public void markSkyddadIdentitet(OperativUppgift uppgift)
   {
      if (uppgift != null)
      {
         uppgift.skyddadIdentitet = isSkyddadIdentitet(uppgift);
      }
   }

   /**
    * A task whose status can't be determined is marked as SID — the safe side, since a missing
    * marking is worse than an extra one (PBFF-FR-07.3).
    */
   private boolean isSkyddadIdentitet(OperativUppgift uppgift)
   {
      try
      {
         var handlaggning = handlaggningAdapter.readHandlaggning(UUID.fromString(uppgift.handlaggningId));
         List<Idtyp> individer = handlaggning.yrkande().individYrkandeRoller().stream()
               .map(roll -> (Idtyp) ImmutableIdtyp.builder()
                     .typId(roll.individ().typId())
                     .varde(roll.individ().varde())
                     .build())
               .toList();
         if (individer.isEmpty())
         {
            // No individ, nobody to protect (PBFF-FR-07.2).
            return false;
         }
         return sidAdapter.containsSid(individer);
      }
      catch (HandlaggningException | SidException | RuntimeException e)
      {
         // Only ids and the error type: the individer are personnummer and must never be logged
         // (PBFF-NFR-02.2).
         LOGGER.warn("Could not get SID status for uppgiftId={} handlaggningId={} ({}), marking it as SID",
               uppgift.uppgiftId, uppgift.handlaggningId, errorType(e));
         return true;
      }
   }

   private static String errorType(Exception e)
   {
      if (e instanceof SidException sidException)
      {
         return "SID " + sidException.getErrorType();
      }
      if (e instanceof HandlaggningException handlaggningException)
      {
         return "handlaggning " + handlaggningException.getErrorType();
      }
      return e.getClass().getSimpleName();
   }
}
