package mg.association.logement.controller;

import java.util.Map;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import java.time.Instant;
import java.util.List;
import mg.association.logement.entity.ResponsableAutorise;
import mg.association.logement.repository.ResponsableAutoriseRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.service.InvitationResponsableService;

@RestController
@RequestMapping("/api/auth/invitations")
public class InvitationResponsableController {
    private final InvitationResponsableService service;
    private final ResponsableAutoriseRepository responsables;
    public InvitationResponsableController(InvitationResponsableService service, ResponsableAutoriseRepository responsables) {
        this.service = service;
        this.responsables = responsables;
    }

    public record ResponsableDto(Long id, String nom, String email, Instant dateAjout, boolean actif) {}

    @GetMapping("/responsables")
    public List<ResponsableDto> listerResponsables(Authentication auth) {
        verifierResponsableActif(auth);
        return responsables.findAll().stream()
            .sorted((a, b) -> b.getDateCreation().compareTo(a.getDateCreation()))
            .map(r -> new ResponsableDto(r.getId(), r.getNomAffiche(), r.getEmail(), r.getDateCreation(), r.isActif()))
            .toList();
    }

    @PostMapping
    public InvitationResponsableService.InvitationCreee creer(Authentication auth) {
        OidcUser user = verifierResponsableActif(auth);
        return service.creer(user.getEmail());
    }

    private OidcUser verifierResponsableActif(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof OidcUser user)
                || user.getEmail() == null
                || responsables.findByEmailIgnoreCaseAndActifTrue(user.getEmail()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Accès réservé aux responsables autorisés.");
        }
        return user;
    }

    @GetMapping("/verifier")
    public InvitationResponsableService.InvitationInfo verifier(@RequestParam String token) {
        return service.verifier(token);
    }

    @GetMapping("/preparer")
    public Map<String, String> preparer(@RequestParam String token, HttpSession session) {
        var info = service.verifier(token);
        if (!info.valide()) throw new ResponseStatusException(HttpStatus.GONE, info.message());
        session.setAttribute("invitation_responsable_token", token);
        return Map.of("status", "ready");
    }
}
