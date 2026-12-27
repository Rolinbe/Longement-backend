package mg.association.logement.controller;

import java.util.Map;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.service.InvitationResponsableService;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {
    private final InvitationResponsableService invitations;
    public AuthController(InvitationResponsableService invitations) { this.invitations = invitations; }

    @GetMapping("/api/auth/preparer")
    public Map<String, String> preparerInvitation(@org.springframework.web.bind.annotation.RequestParam String token, HttpSession session) {
        var info = invitations.verifier(token);
        if (!info.valide()) throw new ResponseStatusException(HttpStatus.GONE, info.message());
        session.setAttribute("invitation_responsable_token", token);
        return Map.of("status", "ready");
    }

    @GetMapping("/api/auth/me")
    public Map<String, Object> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof OAuth2User user)) {
            return Map.of("authenticated", false);
        }
        return Map.of(
            "authenticated", true,
            "email", user.getAttribute("email"),
            "name", user.getAttribute("name") == null ? "Responsable" : user.getAttribute("name")
        );
    }
}
