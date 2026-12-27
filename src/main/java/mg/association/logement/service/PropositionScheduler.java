package mg.association.logement.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Maintient les propositions à jour même lorsque le responsable n'est pas connecté.
 * Le service vérifie lui-même les places libres et évite les doublons.
 */
@Component
public class PropositionScheduler {
    private static final Logger log = LoggerFactory.getLogger(PropositionScheduler.class);
    private final PropositionService propositionService;

    public PropositionScheduler(PropositionService propositionService) {
        this.propositionService = propositionService;
    }

    @Scheduled(
        initialDelayString = "${assistant.propositions.initial-delay-ms:15000}",
        fixedDelayString = "${assistant.propositions.interval-ms:300000}"
    )
    public void actualiserPropositions() {
        try {
            var nouvelles = propositionService.generer();
            if (!nouvelles.isEmpty()) {
                log.info("{} nouvelle(s) proposition(s) générée(s) automatiquement.", nouvelles.size());
            }
        } catch (Exception e) {
            // Une absence de campagne active ou de place disponible ne doit pas arrêter le planificateur.
            log.debug("Génération automatique des propositions ignorée : {}", e.getMessage());
        }
    }
}
