package mg.association.logement.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Surveillance périodique côté serveur, même sans responsable connecté. */
@Component
public class AgentSurveillanceScheduler {
    private static final Logger log = LoggerFactory.getLogger(AgentSurveillanceScheduler.class);
    private final AgentDiagnosticService diagnostic;

    public AgentSurveillanceScheduler(AgentDiagnosticService diagnostic) { this.diagnostic = diagnostic; }

    @Scheduled(initialDelayString = "${assistant.surveillance.initial-delay-ms:20000}",
               fixedDelayString = "${assistant.surveillance.interval-ms:300000}")
    public void surveillerApplication() {
        try {
            var rapport = diagnostic.analyser();
            log.info("Surveillance AESNA : {} alerte(s). {}",
                rapport.get("nombreAlertes"), rapport.get("resume"));
        } catch (Exception e) {
            log.error("Échec de la surveillance AESNA : {}", e.getMessage());
        }
    }
}
