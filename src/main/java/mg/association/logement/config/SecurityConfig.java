package mg.association.logement.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import jakarta.servlet.http.HttpSession;
import mg.association.logement.service.InvitationResponsableService;
import mg.association.logement.repository.ResponsableAutoriseRepository;

@Configuration
public class SecurityConfig {
    @Bean
    @Order(1)
    SecurityFilterChain invitationPreparationChain(HttpSecurity http) throws Exception {
        return http.securityMatcher(request -> "GET".equals(request.getMethod())
                && request.getRequestURI().endsWith("/api/auth/preparer"))
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .headers(headers -> headers.frameOptions(frame -> frame.deny()))
            .build();
    }

    @Bean
    OAuth2UserService<OidcUserRequest, OidcUser> googleUserService() {
        return request -> {
            OidcUser user = new OidcUserService().loadUser(request);
            if (user.getEmail() == null || !Boolean.TRUE.equals(user.getEmailVerified())) {
                throw new OAuth2AuthenticationException(new OAuth2Error("unverified_email"),
                    "Une adresse Google vérifiée est nécessaire.");
            }
            return user;
        };
    }

    @Bean
    AuthenticationSuccessHandler googleSuccessHandler(InvitationResponsableService invitations,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) {
        return (request, response, authentication) -> {
            OidcUser user = (OidcUser) authentication.getPrincipal();
            HttpSession session = request.getSession(false);
            String token = session == null ? null : (String) session.getAttribute("invitation_responsable_token");
            try {
                invitations.autoriserConnexion(user.getEmail(), user.getFullName(), token);
                if (session != null) session.removeAttribute("invitation_responsable_token");
                response.sendRedirect(frontendUrl + "/?oauth=success");
            } catch (Exception e) {
                if (session != null) session.removeAttribute("invitation_responsable_token");
                response.sendRedirect(frontendUrl + "/?oauth=error");
            }
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            OAuth2UserService<OidcUserRequest, OidcUser> googleUserService,
            AuthenticationSuccessHandler googleSuccessHandler,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl,
            @Value("${server.servlet.session.cookie.secure:false}") boolean secureCookies) throws Exception {
        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepository.setCookieName("XSRF-TOKEN");
        csrfRepository.setHeaderName("X-XSRF-TOKEN");
        csrfRepository.setCookiePath("/");
        csrfRepository.setCookieCustomizer(cookie -> cookie.path("/").sameSite("Lax")
            .secure(secureCookies).httpOnly(true));

        return http.csrf(csrf -> csrf
                .csrfTokenRepository(csrfRepository)
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/health", "/api/auth/me", "/api/auth/csrf", "/api/auth/preparer").permitAll()
                .requestMatchers(request -> "GET".equals(request.getMethod())
                    && (request.getRequestURI().endsWith("/api/auth/invitations/verifier")
                        || request.getRequestURI().endsWith("/api/auth/invitations/preparer"))).permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .headers(headers -> headers
                .frameOptions(frame -> frame.deny())
                .referrerPolicy(referrer -> referrer.policy(
                    org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31_536_000)))
            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(userInfo -> userInfo.oidcUserService(googleUserService))
                .successHandler(googleSuccessHandler)
                .failureUrl(frontendUrl + "/?oauth=error"))
            .logout(logout -> logout.logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((request, response, authentication) -> response.setStatus(204))
                .invalidateHttpSession(true).clearAuthentication(true).deleteCookies("JSESSIONID"))
            .build();
    }
}
