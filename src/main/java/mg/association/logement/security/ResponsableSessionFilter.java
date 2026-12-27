package mg.association.logement.security;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.filter.OncePerRequestFilter;
import mg.association.logement.repository.ResponsableAutoriseRepository;

public class ResponsableSessionFilter extends OncePerRequestFilter {
    private final ResponsableAutoriseRepository responsables;

    public ResponsableSessionFilter(ResponsableAutoriseRepository responsables) {
        this.responsables = responsables;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/api/") || path.equals("/api/health")
            || path.equals("/api/auth/me") || path.equals("/api/auth/csrf")
            || path.equals("/api/auth/invitations/verifier")
            || path.equals("/api/auth/invitations/preparer");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof OidcUser user) {
            String email = user.getEmail();
            if (email == null || responsables.findByEmailIgnoreCaseAndActifTrue(email).isEmpty()) {
                SecurityContextHolder.clearContext();
                HttpSession session = request.getSession(false);
                if (session != null) session.invalidate();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setHeader("Cache-Control", "no-store");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
