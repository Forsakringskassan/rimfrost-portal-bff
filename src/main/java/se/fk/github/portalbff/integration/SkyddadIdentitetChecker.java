package se.fk.github.portalbff.integration;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.context.ManagedExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.fk.github.portalbff.model.OperativUppgift;
import se.fk.rimfrost.framework.handlaggning.adapter.HandlaggningAdapter;
import se.fk.rimfrost.framework.handlaggning.exception.HandlaggningException;
import se.fk.rimfrost.framework.sid.adapter.SidAdapter;
import se.fk.rimfrost.framework.sid.exception.SidException;
import se.fk.rimfrost.framework.sid.model.Idtyp;
import se.fk.rimfrost.framework.sid.model.ImmutableIdtyp;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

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

   @Inject
   ManagedExecutor executor;

   // The adapters' HTTP clients have no timeouts, so a hanging service-handlaggning or
   // service-sid would otherwise hang the task endpoints (PBFF-FR-07.3).
   @ConfigProperty(name = "portal.sid.timeout", defaultValue = "PT2S")
   Duration timeout;

   // Since handlaggning-adapter 2.0.0 the caller passes the base URL on each call.
   @ConfigProperty(name = "handlaggning.api.base-url")
   String handlaggningBaseUrl;

   /**
    * Sets {@code skyddadIdentitet} on each task. Each handläggning is looked up once, in parallel,
    * and everything not answered within {@code portal.sid.timeout} is marked as SID.
    */
   public void markSkyddadIdentitet(List<OperativUppgift> uppgifter)
   {
      Map<String, CompletableFuture<Boolean>> perHandlaggning = new HashMap<>();
      for (OperativUppgift uppgift : uppgifter)
      {
         if (uppgift != null)
         {
            perHandlaggning.computeIfAbsent(String.valueOf(uppgift.handlaggningId),
                  id -> CompletableFuture.supplyAsync(() -> isSkyddadIdentitet(uppgift), executor));
         }
      }
      long deadline = System.nanoTime() + timeout.toNanos();
      for (OperativUppgift uppgift : uppgifter)
      {
         if (uppgift != null)
         {
            uppgift.skyddadIdentitet = await(perHandlaggning.get(String.valueOf(uppgift.handlaggningId)),
                  deadline, uppgift);
         }
      }
   }

   public void markSkyddadIdentitet(OperativUppgift uppgift)
   {
      if (uppgift != null)
      {
         markSkyddadIdentitet(List.of(uppgift));
      }
   }

   private boolean await(CompletableFuture<Boolean> result, long deadline, OperativUppgift uppgift)
   {
      try
      {
         return result.get(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
      }
      catch (TimeoutException e)
      {
         LOGGER.warn("SID status for uppgiftId={} handlaggningId={} not ready within {}, marking it as SID",
               uppgift.uppgiftId, uppgift.handlaggningId, timeout);
         return true;
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         return true;
      }
      catch (ExecutionException e)
      {
         // isSkyddadIdentitet catches its own errors; this is only a safety net.
         return true;
      }
   }

   /**
    * A task whose status can't be determined is marked as SID — the safe side, since a missing
    * marking is worse than an extra one (PBFF-FR-07.3).
    */
   private boolean isSkyddadIdentitet(OperativUppgift uppgift)
   {
      if (uppgift.handlaggningId == null || uppgift.handlaggningId.isBlank())
      {
         LOGGER.warn("uppgiftId={} has no handlaggningId, marking it as SID", uppgift.uppgiftId);
         return true;
      }
      try
      {
         var handlaggning = handlaggningAdapter.readHandlaggning(handlaggningBaseUrl, UUID.fromString(uppgift.handlaggningId));
         List<Idtyp> individer = handlaggning.yrkande().rollerIYrkande().stream()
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
