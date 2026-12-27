package mg.association.logement.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.entity.InvitationResponsable;
import mg.association.logement.entity.ResponsableAutorise;
import mg.association.logement.repository.InvitationResponsableRepository;
import mg.association.logement.repository.ResponsableAutoriseRepository;

@Service
public class InvitationResponsableService {
    private final InvitationResponsableRepository invitations;
    private final ResponsableAutoriseRepository responsables;
    private final String bootstrapEmails;
    private final String frontendUrl;
    private final SecureRandom random = new SecureRandom();

    public InvitationResponsableService(InvitationResponsableRepository invitations,
            ResponsableAutoriseRepository responsables,
            @Value("${app.security.google.allowed-emails:}") String bootstrapEmails,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) {
        this.invitations = invitations;
        this.responsables = responsables;
        this.bootstrapEmails = bootstrapEmails;
        this.frontendUrl = frontendUrl;
    }

    public record InvitationCreee(String url, Instant expireLe) {}
    public record InvitationInfo(boolean valide, String message, Instant expireLe) {}

    @Transactional
    public InvitationCreee creer(String createur) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant now = Instant.now();
        InvitationResponsable invitation = new InvitationResponsable();
        invitation.setTokenHash(hash(token));
        invitation.setCreePar(createur.toLowerCase(Locale.ROOT));
        invitation.setDateCreation(now);
        invitation.setDateExpiration(now.plus(24, ChronoUnit.HOURS));
        invitations.save(invitation);
        return new InvitationCreee(frontendUrl + "/?invitation=" + token, invitation.getDateExpiration());
    }

    @Transactional(readOnly = true)
    public InvitationInfo verifier(String token) {
        InvitationResponsable i = trouver(token);
        if (i == null || i.getDateUtilisation() != null || !i.getDateExpiration().isAfter(Instant.now()))
            return new InvitationInfo(false, "Ce lien d’invitation est invalide, expiré ou déjà utilisé.", null);
        return new InvitationInfo(true, "Invitation valide. Connectez-vous avec Google pour rejoindre l’espace.", i.getDateExpiration());
    }

    @Transactional
    public void autoriserConnexion(String email, String nom, String token) {
        String normalized = email.toLowerCase(Locale.ROOT).trim();
        var compteExistant = responsables.findByEmailIgnoreCase(normalized);
        if (compteExistant.isPresent()) {
            if (compteExistant.get().isActif()) return;
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce compte responsable a été désactivé.");
        }

        boolean bootstrap = java.util.Arrays.stream(bootstrapEmails.split(","))
            .map(String::trim).filter(s -> !s.isBlank())
            .anyMatch(s -> s.equalsIgnoreCase(normalized));

        InvitationResponsable invitation = null;
        if (!bootstrap && token != null && !token.isBlank()) {
            invitation = invitations.findByTokenHashForUpdate(hash(token)).orElse(null);
            if (invitation == null || invitation.getDateUtilisation() != null
                    || !invitation.getDateExpiration().isAfter(Instant.now())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invitation invalide, expirée ou déjà utilisée.");
            }
        } else if (!bootstrap) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Un lien d’invitation valide est nécessaire.");
        }

        ResponsableAutorise responsable = new ResponsableAutorise();
        responsable.setEmail(normalized);
        responsable.setNomAffiche(nom);
        responsable.setDateCreation(Instant.now());
        responsable.setActif(true);
        responsables.save(responsable);

        if (invitation != null) {
            invitation.setDateUtilisation(Instant.now());
            invitation.setUtilisePar(normalized);
            invitations.save(invitation);
        }
    }

    private InvitationResponsable trouver(String token) {
        if (token == null || token.isBlank()) return null;
        return invitations.findByTokenHash(hash(token)).orElse(null);
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException("Impossible de vérifier l’invitation.", e); }
    }
}
