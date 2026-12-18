package org.iesalixar.daw2.dwese2627_ud04_examen.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

/** Construye URLs públicas a partir de app.public-base-url (application.properties). */
@Service
public class AppUrlServiceImpl implements AppUrlService {

    // URL pública de la aplicación (app.public-base-url)
    @Value("${app.public-base-url}")
    private String publicBaseUrl;

    // Ruta del formulario de reseteo (por defecto /auth/reset-password)
    @Value("${app.password-reset.path:/auth/reset-password}")
    private String resetPath;

    /**
     * Une la URL base, la ruta del reseteo y el token como parámetro.
     *
     * @param rawToken token sin cifrar.
     * @return la URL completa del enlace.
     */
    @Override
    public String buildResetUrl(String rawToken) {
        return UriComponentsBuilder.fromUriString(publicBaseUrl)
                .path(resetPath)
                .queryParam("token", rawToken)
                .build(true)
                .toUriString();
    }
}
