package org.iesalixar.daw2.dwese2627_ud04_examen.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Locale;

/**
 * Controlador de la página de login (formulario, GitHub y Google).
 */
@Controller
public class LoginController {

    // Traduce las claves de los mensajes al idioma del usuario
    @Autowired
    private MessageSource messageSource;

    /**
     * Página de login. Si el login con GitHub/Google ha fallado, CustomOAuth2FailureHandler
     * deja en la sesión la clave del mensaje: aquí se traduce, se pasa a la vista y se borra.
     *
     * @param request petición HTTP, para leer la sesión.
     * @param model   modelo de la vista.
     * @param locale  idioma del usuario.
     * @return la plantilla del login.
     */
    @GetMapping("/login")
    public String login(HttpServletRequest request, Model model, Locale locale) {
        String errorMessageKey = (String) request.getSession().getAttribute("errorMessageKey");
        if (errorMessageKey != null) {
            model.addAttribute("errorMessage", messageSource.getMessage(errorMessageKey, null, locale));
            request.getSession().removeAttribute("errorMessageKey");
        }
        return "views/login/login";
    }
}
