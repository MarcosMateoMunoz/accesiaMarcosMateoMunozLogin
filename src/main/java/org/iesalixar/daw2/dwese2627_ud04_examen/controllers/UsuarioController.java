package org.iesalixar.daw2.dwese2627_ud04_examen.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoDuplicadoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoNoEncontradoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioDetalleDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.UsuarioActualizarDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.Usuario;
import org.iesalixar.daw2.dwese2627_ud04_examen.services.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/usuarios")
public class UsuarioController {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listarUsuarios(
            @PageableDefault(size = 10, sort = "correo", direction = Sort.Direction.ASC) Pageable pageable,
            Model model,
            Locale locale) {

        logger.info("Listando usuarios page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        try {
            Page<UsuarioDTO> listUsuariosDTOs = usuarioService.list(pageable);

            logger.info("Se han cargado {} usuarios en la página {}.",
                    listUsuariosDTOs.getNumberOfElements(), listUsuariosDTOs.getNumber());

            model.addAttribute("page", listUsuariosDTOs);

            String sortParam = "correo,asc";

            if (listUsuariosDTOs.getSort().isSorted()) {
                Sort.Order order = listUsuariosDTOs.getSort().iterator().next();
                sortParam = order.getProperty() + "," + order.getDirection().name().toLowerCase();
            }

            model.addAttribute("sortParam", sortParam);

        } catch (Exception e) {
            logger.error("Error al listar los usuarios: {}", e.getMessage(), e);

            String errorMessage = messageSource.getMessage(
                    "msg.usuario-controller.list.error", null, locale);

            model.addAttribute("errorMessage", errorMessage);

            model.addAttribute("page", Page.empty(pageable));

            model.addAttribute("sortParam", "correo,asc");
        }

        return "views/usuario/usuario-list";
    }

    @GetMapping("/new")
    public String mostrarFormularioNuevo(Model model, Locale locale) {
        logger.info("Mostrando formulario para nuevo usuario.");

        model.addAttribute("usuario", new UsuarioCrearDTO());

        model.addAttribute("allRoles", usuarioService.listarTodosRoles());

        return "views/usuario/usuario-form";
    }

    @GetMapping("/edit")
    public String mostrarFormularioEditar(@RequestParam("id") Long id,
                               Model model,
                               RedirectAttributes ra,
                               Locale locale) {

        logger.info("Mostrando formulario de edición para el usuario con ID {}", id);

        try {
            UsuarioActualizarDTO usuarioDTO = usuarioService.obtenerParaEditar(id);
            model.addAttribute("usuario", usuarioDTO);

            model.addAttribute("allRoles", usuarioService.listarTodosRoles());

            return "views/usuario/usuario-form";

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el usuario con ID {}", id);
            String msg = messageSource.getMessage("msg.usuario-controller.edit.notfound", null, locale);
            ra.addFlashAttribute("errorMessage", msg);
            return "redirect:/usuarios";

        } catch (Exception e) {
            logger.error("Error al obtener el usuario con ID {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.usuario-controller.edit.error", null, locale);
            ra.addFlashAttribute("errorMessage", msg);
            return "redirect:/usuarios";
        }
    }

    @PostMapping("/insert")
    public String insertarUsuario(@Valid @ModelAttribute("usuario") UsuarioCrearDTO usuarioDTO,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {

        logger.info("Insertando nuevo usuario con correo {}", usuarioDTO.getCorreo());

        try {
            if (result.hasErrors()) {
                model.addAttribute("allRoles", usuarioService.listarTodosRoles());
                return "views/usuario/usuario-form";
            }

            usuarioService.create(usuarioDTO);
            logger.info("Usuario {} insertado con éxito.", usuarioDTO.getCorreo());
            return "redirect:/usuarios";

        } catch (RecursoDuplicadoException ex) {
            logger.warn("El correo {} ya existe.", usuarioDTO.getCorreo());
            String errorMessage = messageSource.getMessage("msg.usuario-controller.insert.emailExist", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/usuarios/new";

        } catch (Exception e) {
            logger.error("Error al insertar el usuario {}: {}", usuarioDTO.getCorreo(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.usuario-controller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/usuarios/new";
        }
    }

    @PostMapping("/update")
    public String actualizarUsuario(@Valid @ModelAttribute("usuario") UsuarioActualizarDTO usuarioDTO,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {

        logger.info("Actualizando usuario con ID {}", usuarioDTO.getId());

        try {
            if (result.hasErrors()) {
                model.addAttribute("allRoles", usuarioService.listarTodosRoles());
                return "views/usuario/usuario-form";
            }

            usuarioService.update(usuarioDTO);
            logger.info("Usuario con ID {} actualizado con éxito.", usuarioDTO.getId());
            return "redirect:/usuarios";

        } catch (RecursoDuplicadoException ex) {
            logger.warn("El correo {} ya existe para otro usuario.", usuarioDTO.getCorreo());
            String errorMessage = messageSource.getMessage("msg.usuario-controller.update.emailExist", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/usuarios/edit?id=" + usuarioDTO.getId();

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el usuario con ID {}", usuarioDTO.getId());
            String notFound = messageSource.getMessage("msg.usuario-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", notFound);
            return "redirect:/usuarios";

        } catch (Exception e) {
            logger.error("Error al actualizar el usuario con ID {}: {}", usuarioDTO.getId(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.usuario-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/usuarios/edit?id=" + usuarioDTO.getId();
        }
    }

    @PostMapping("/delete")
    public String eliminarUsuario(@RequestParam("id") Long id,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {

        logger.info("Eliminando usuario con ID {}", id);

        try {
            usuarioService.delete(id);
            logger.info("Usuario con ID {} eliminado con éxito.", id);
            return "redirect:/usuarios";

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el usuario con ID {}", id);
            String notFound = messageSource.getMessage("msg.usuario-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", notFound);
            return "redirect:/usuarios";

        } catch (Exception e) {
            logger.error("Error al eliminar el usuario con ID {}: {}", id, e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.usuario-controller.delete.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/usuarios";
        }
    }

    @GetMapping("/detail")
    public String mostrarDetalle(@RequestParam("id") Long id,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {

        logger.info("Mostrando detalle del usuario con ID {}", id);

        try {
            UsuarioDetalleDTO usuarioDTO = usuarioService.obtenerDetalle(id);
            model.addAttribute("usuario", usuarioDTO);
            return "views/usuario/usuario-detail";

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el usuario con ID {}", id);
            String msg = messageSource.getMessage("msg.usuario-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/usuarios";

        } catch (Exception e) {
            logger.error("Error al obtener el detalle del usuario {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.usuario-controller.detail.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/usuarios";
        }
    }
}
