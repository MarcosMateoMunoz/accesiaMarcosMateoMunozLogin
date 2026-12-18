package org.iesalixar.daw2.dwese2627_ud04_examen.handlers;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.iesalixar.daw2.dwese2627_ud04_examen.daos.UsuarioDAO;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.iesalixar.daw2.dwese2627_ud04_examen.services.CustomUserDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;

@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(CustomOAuth2SuccessHandler.class);

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private CustomOAuth2FailureHandler customOAuth2FailureHandler;

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        OAuth2AuthenticationToken token =
                (OAuth2AuthenticationToken) authentication;

        String provider = token.getAuthorizedClientRegistrationId();

        OAuth2User oAuth2User = token.getPrincipal();

        Usuario user;

        try {
            user = findLocalUser(provider, oAuth2User, token);

        } catch (RestClientException | OAuth2AuthenticationException ex) {

            logger.error("Error al consultar el correo del proveedor {}", provider);

            customOAuth2FailureHandler.onAuthenticationFailure(
                    request,
                    response,
                    new OAuth2AuthenticationException("oauth2_error")
            );

            return;
        }

        if (user == null) {

            logger.warn("Login con {} de una cuenta no registrada", provider);

            customOAuth2FailureHandler.onAuthenticationFailure(
                    request,
                    response,
                    new OAuth2AuthenticationException("user_not_registered")
            );

            return;
        }

        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(user.getCorreo());

        if (!userDetails.isEnabled() || !userDetails.isAccountNonLocked()) {

            customOAuth2FailureHandler.onAuthenticationFailure(
                    request,
                    response,
                    new OAuth2AuthenticationException("user_disabled")
            );

            return;
        }

        UsernamePasswordAuthenticationToken localAuth =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(localAuth);

        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(
                context,
                request,
                response
        );

        logger.info("Login con {} como {}", provider, user.getCorreo());

        response.sendRedirect("/");
    }

    private Usuario findLocalUser(String provider,
                                  OAuth2User oAuth2User,
                                  OAuth2AuthenticationToken token) {

        String email;

        if ("google".equals(provider)) {

            email = oAuth2User.getAttribute("email");

            if (!Boolean.TRUE.equals(
                    oAuth2User.getAttribute("email_verified"))) {
                return null;
            }

        } else if ("github".equals(provider)) {

            email = obtenerCorreoGithub(token);

        } else {
            return null;
        }

        if (email == null || email.isBlank()) {
            logger.warn("El proveedor {} no ha devuelto un correo verificado",
                    provider);
            return null;
        }

        return usuarioDAO.buscarPorCorreo(email.trim()).orElse(null);
    }

    private String obtenerCorreoGithub(OAuth2AuthenticationToken token) {

        OAuth2AuthorizedClient client =
                authorizedClientService.loadAuthorizedClient(
                        token.getAuthorizedClientRegistrationId(),
                        token.getName()
                );

        if (client == null) {
            throw new OAuth2AuthenticationException("client_not_found");
        }

        String accessToken = client.getAccessToken().getTokenValue();

        RestClient restClient = RestClient.create();

        GithubEmail[] emails = restClient.get()
                .uri("https://api.github.com/user/emails")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .header("Accept", "application/vnd.github+json")
                .retrieve()
                .body(GithubEmail[].class);

        if (emails != null) {

            for (GithubEmail email : emails) {

                if (email.primary() && email.verified()) {
                    return email.email();
                }
            }
        }

        return null;
    }

    public record GithubEmail(
            String email,
            boolean primary,
            boolean verified
    ) {
    }
}