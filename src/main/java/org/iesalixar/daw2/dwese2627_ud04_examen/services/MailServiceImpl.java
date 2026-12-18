package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

/** Envío de correos por SMTP (JavaMailSender) con el cuerpo generado por Thymeleaf. */
@Service
public class MailServiceImpl implements MailService {

    // Envía el correo por SMTP con la configuración spring.mail.* del .env
    @Autowired
    private JavaMailSender mailSender;

    // Traduce el asunto del correo
    @Autowired
    private MessageSource messageSource;

    // Genera el HTML del correo a partir de una plantilla Thymeleaf
    @Autowired
    private SpringTemplateEngine templateEngine;

    // Remitente (spring.mail.from)
    @Value("${spring.mail.from:}")
    private String defaultFrom;

    /**
     * Genera el HTML con la plantilla, traduce el asunto y envía el correo.
     *
     * @param to           destinatario.
     * @param subjectKey   clave del asunto.
     * @param templateName plantilla del cuerpo.
     * @param variables    variables de la plantilla.
     * @param locale       idioma del correo.
     * @throws IllegalStateException si no se puede enviar el correo.
     */
    @Override
    public void sendTemplate(String to, String subjectKey, String templateName,
                             Map<String, Object> variables, Locale locale) {
        String subject = messageSource.getMessage(subjectKey, null, locale);

        Context ctx = new Context(locale);
        ctx.setVariables(variables);
        ctx.setVariable("subject", subject);
        ctx.setVariable("lang", locale.getLanguage());
        String html = templateEngine.process(templateName, ctx);

        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, StandardCharsets.UTF_8.name());
            if (defaultFrom != null && !defaultFrom.isBlank()) {
                helper.setFrom(defaultFrom);
            }
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(msg);
        } catch (MessagingException e) {
            throw new IllegalStateException("No se pudo enviar el correo", e);
        }
    }
}
