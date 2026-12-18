package org.iesalixar.daw2.dwese2627_ud04_examen.controllers;

import java.security.Principal;
import jakarta.validation.Valid;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.PerfilUsuarioFormularioDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.ArchivoInvalidoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoNoEncontradoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.services.PerfilUsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/perfil")
public class PerfilUsuarioController {

    private static final Logger logger = LoggerFactory.getLogger(PerfilUsuarioController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private PerfilUsuarioService perfilUsuarioService;

    @GetMapping("/edit")
    public String mostrarFormularioPerfil(Model model, Locale locale, Principal principal) {
        String correo = principal.getName();
        logger.info("Mostrando formulario de perfil para el usuario logueado {}", correo);

        try {
            PerfilUsuarioFormularioDTO formDto = perfilUsuarioService.obtenerFormularioPorCorreo(correo);
            model.addAttribute("perfilUsuarioForm", formDto);
            return "views/perfil-usuario/perfil-usuario-form";

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el usuario para cargar el perfil: {}", ex.getMessage());
            String errorMessage = messageSource.getMessage("msg.usuario-controller.edit.notfound", null, locale);
            model.addAttribute("errorMessage", errorMessage);
            return "views/perfil-usuario/perfil-usuario-form";

        } catch (Exception ex) {
            logger.error("Error inesperado cargando el formulario de perfil: {}", ex.getMessage(), ex);
            String errorMessage = messageSource.getMessage("msg.perfilUsuario.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
            return "views/perfil-usuario/perfil-usuario-form";
        }
    }

    @PostMapping("/update")
    public String actualizarPerfil(@Valid @ModelAttribute("perfilUsuarioForm") PerfilUsuarioFormularioDTO perfilDto,
                                BindingResult result,
                                @RequestParam(value = "archivoImagenPerfil", required = false) MultipartFile archivoImagenPerfil,
                                RedirectAttributes redirectAttributes,
                                Locale locale, Principal principal) {
        logger.info("Actualizando perfil para idUsuario={}", perfilDto.getIdUsuario());

        if (result.hasErrors()) {
            logger.warn("Errores de validación en el formulario de perfil para idUsuario={}", perfilDto.getIdUsuario());
            return "views/perfil-usuario/perfil-usuario-form";
        }
        try {

            perfilUsuarioService.actualizarPerfil(perfilDto, archivoImagenPerfil, principal.getName());

            String successMessage = messageSource.getMessage("msg.perfilUsuario.success", null, locale);
            redirectAttributes.addFlashAttribute("successMessage", successMessage);
        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se pudo actualizar el perfil porque falta un recurso: {}", ex.getMessage());
            String errorMessage = messageSource.getMessage("msg.usuario-controller.edit.notfound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        } catch (ArchivoInvalidoException ex) {
            logger.warn("Imagen de perfil inválida: {}", ex.getMessage());

            String errorMessage = messageSource.getMessage("msg.perfilUsuario.image.invalid", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        } catch (Exception ex) {
            logger.error("Error inesperado actualizando el perfil: {}", ex.getMessage(), ex);
            String errorMessage = messageSource.getMessage("msg.perfilUsuario.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }

        return "redirect:/perfil/edit";
    }
}
