package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import java.util.Locale;
import java.util.Map;

/**
 * Envío de correos de la aplicación.
 */
public interface MailService {
    /**
     * Envía un correo HTML generado con una plantilla Thymeleaf.
     *
     * @param to           destinatario.
     * @param subjectKey   clave del asunto en messages_*.properties.
     * @param templateName plantilla Thymeleaf del cuerpo (por ejemplo {@code mail/password-reset}).
     * @param variables    variables que usa la plantilla.
     * @param locale       idioma del correo.
     */
    void sendTemplate(String to, String subjectKey, String templateName, Map<String, Object> variables, Locale locale);
}
