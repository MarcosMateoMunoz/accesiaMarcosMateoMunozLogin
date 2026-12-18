package org.iesalixar.daw2.dwese2627_ud04_examen.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaludoController {

    private static final Logger logger = LoggerFactory.getLogger(SaludoController.class);

    @GetMapping("/hello")
    public String hello(@RequestParam(value = "nombre", defaultValue = "World") String nombre) {

        logger.info("Request received to /hello endpoint with parameter nombre: {}", nombre);

        String greeting = String.format("Hello %s!", nombre);

        logger.debug("Greeting message to be returned: {}", greeting);

        return greeting;
    }
}
