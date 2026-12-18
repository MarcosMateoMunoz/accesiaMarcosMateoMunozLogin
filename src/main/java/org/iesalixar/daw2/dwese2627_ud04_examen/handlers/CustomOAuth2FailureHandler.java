package org.iesalixar.daw2.dwese2627_ud04_examen.handlers;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Se ejecuta cuando falla el login con GitHub o Google (cuenta no registrada, usuario
 * deshabilitado, el usuario cancela en el proveedor...). Limpia la seguridad, invalida
 * la sesión y vuelve al login con un mensaje. Se guarda la CLAVE del mensaje y
 * LoginController la traduce al idioma del usuario.
 */
@Component
public class CustomOAuth2FailureHandler implements AuthenticationFailureHandler {

    // Logger para registrar eventos en esta clase
    private static final Logger logger = LoggerFactory.getLogger(CustomOAuth2FailureHandler.class);

    /**
     * Gestiona el fallo del login con GitHub o Google: limpia la seguridad, invalida la sesión,
     * guarda en una sesión nueva la clave del mensaje de error y redirige al login.
     *
     * @param request   petición HTTP.
     * @param response  respuesta HTTP, para la redirección.
     * @param exception error producido durante el login.
     * @throws IOException      si falla la redirección.
     * @throws ServletException si hay un error del servlet.
     */
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        logger.warn("Falló el login OAuth2");

        // Se borra cualquier autenticación a medias y la sesión
        SecurityContextHolder.clearContext();
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }

        // Código de error OAuth2: el nuestro (user_not_registered, user_disabled) o el del proveedor
        String errorCode = (exception instanceof OAuth2AuthenticationException oauth2Ex)
                ? oauth2Ex.getError().getErrorCode()
                : "";
        String key = switch (errorCode) {
            case "user_not_registered" -> "msg.login.oauth2.notRegistered";
            case "user_disabled" -> "msg.login.oauth2.disabled";
            default -> "msg.login.oauth2.error";
        };
        // request.getSession() crea una sesión nueva; LoginController leerá la clave de aquí
        request.getSession().setAttribute("errorMessageKey", key);
        response.sendRedirect("/login");
    }
}
