package org.iesalixar.daw2.dwese2627_ud04_examen.exceptions;

import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

/**
 * Captura errores que ocurren ANTES de llegar al controller.
 * Si alguien sube un fichero mayor que spring.servlet.multipart.max-file-size,
 * Spring lo rechaza al leer la petición; aquí lo convertimos en un mensaje amable.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    // Traduce el mensaje de error al idioma del usuario
    private final MessageSource messageSource;

    /**
     * Crea el manejador con el {@link MessageSource} inyectado por constructor.
     *
     * @param messageSource fuente de los mensajes i18n.
     */
    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    /**
     * Gestiona la subida de un fichero demasiado grande: vuelve al listado con un mensaje.
     *
     * @param redirectAttributes mensajes flash para la redirección.
     * @param locale             idioma del usuario.
     * @return redirección al listado de publicaciones.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUploadSize(RedirectAttributes redirectAttributes, Locale locale) {
        redirectAttributes.addFlashAttribute("errorMessage",
                messageSource.getMessage("msg.perfilUsuario.image.invalid", null, locale));
        return "redirect:/perfil/edit";
    }
}
