package org.iesalixar.daw2.dwese2627_ud04_examen.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.PasswordResetDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.PasswordResetRequestDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.services.PasswordResetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

/**
 * "¿Olvidaste tu contraseña?" y restablecimiento con el token que llega por correo.
 * No revela si un email está registrado y el token es de un solo uso y caduca.
 */
@Controller
@RequestMapping("/auth")
public class PasswordResetController {

    // Plantillas de las dos pantallas del reseteo
    private static final String FORGOT_VIEW = "views/reset-password/forgot-password";
    private static final String RESET_VIEW = "views/reset-password/reset-password";

    // Lógica del reseteo: crear el token, enviar el correo y cambiar la contraseña
    @Autowired
    private PasswordResetService passwordResetService;

    // Traduce las claves de los mensajes al idioma del usuario
    @Autowired
    private MessageSource messageSource;

    /**
     * Muestra el formulario "¿Olvidaste tu contraseña?" (pide el email).
     *
     * @param model modelo de la vista.
     * @return la plantilla del formulario.
     */
    @GetMapping("/forgot-password")
    public String showForgotPasswordForm(Model model) {
        model.addAttribute("dto", new PasswordResetRequestDTO());
        return FORGOT_VIEW;
    }

    /**
     * Procesa el formulario: si el email existe, genera un token y envía el enlace por correo.
     * Siempre muestra el mismo mensaje, exista o no el email, para no revelar qué cuentas hay.
     *
     * @param dto                email escrito por el usuario.
     * @param result             errores de validación del formulario.
     * @param request            petición HTTP, para guardar la IP y el navegador.
     * @param redirectAttributes mensajes flash para la redirección.
     * @param locale             idioma del usuario.
     * @return redirección al mismo formulario (patrón PRG).
     */
    @PostMapping("/forgot-password")
    public String handleForgotPassword(@Valid @ModelAttribute("dto") PasswordResetRequestDTO dto,
                                       BindingResult result,
                                       HttpServletRequest request,
                                       RedirectAttributes redirectAttributes,
                                       Locale locale) {
        if (result.hasErrors()) {
            return FORGOT_VIEW;
        }
        // IP y navegador para auditoría
        try {
            passwordResetService.requestPasswordReset(dto.getEmail(), request.getRemoteAddr(),
                    request.getHeader("User-Agent"));
        } catch (org.springframework.mail.MailException | IllegalStateException ex) {
            org.slf4j.LoggerFactory.getLogger(PasswordResetController.class).warn("No se pudo enviar el correo de recuperación");
        }
        // Mismo mensaje exista o no el email (anti-enumeración)
        redirectAttributes.addFlashAttribute("successMessage",
                messageSource.getMessage("msg.password-reset.request.sent", null, locale));
        return "redirect:/auth/forgot-password";
    }

    /**
     * Muestra el formulario para escribir la contraseña nueva. Es la página a la que lleva
     * el enlace del correo; el token viaja en un campo oculto.
     *
     * @param token token recibido por correo.
     * @param model modelo de la vista.
     * @return la plantilla del formulario.
     */
    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam("token") String token, Model model) {
        PasswordResetDTO dto = new PasswordResetDTO();
        dto.setToken(token);
        model.addAttribute("dto", dto);
        return RESET_VIEW;
    }

    /**
     * Cambia la contraseña si el token es válido (existe, no ha caducado y no se ha usado).
     *
     * @param dto                token, contraseña nueva y su repetición.
     * @param result             errores de validación del formulario.
     * @param redirectAttributes mensajes flash para la redirección.
     * @param locale             idioma del usuario.
     * @return redirección al login si todo va bien, o al formulario de "olvidé" si el token no vale.
     */
    @PostMapping("/reset-password")
    public String handleResetPassword(@Valid @ModelAttribute("dto") PasswordResetDTO dto,
                                      BindingResult result,
                                      RedirectAttributes redirectAttributes,
                                      Locale locale) {
        // Validación cruzada: las dos contraseñas tienen que coincidir
        if (dto.getNewPassword() != null && !dto.getNewPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "msg.password-reset.mismatch");
        }
        if (result.hasErrors()) {
            return RESET_VIEW;
        }
        try {
            passwordResetService.resetPassword(dto.getToken(), dto.getNewPassword());
            redirectAttributes.addFlashAttribute("successMessage",
                    messageSource.getMessage("msg.password-reset.success", null, locale));
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            // Mensaje genérico: no se distingue "no existe", "caducado" o "ya usado"
            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage("msg.password-reset.invalid", null, locale));
            return "redirect:/auth/forgot-password";
        }
    }
}
