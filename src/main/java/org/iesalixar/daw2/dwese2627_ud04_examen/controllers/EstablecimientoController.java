package org.iesalixar.daw2.dwese2627_ud04_examen.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.AccessDeniedException;
import java.security.Principal;
import jakarta.validation.Valid;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoDuplicadoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoNoEncontradoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoDetalleDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.EstablecimientoActualizarDTO;

import org.iesalixar.daw2.dwese2627_ud04_examen.services.EstablecimientoService;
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
@PreAuthorize("hasRole('USER')")
@RequestMapping("/establecimientos")
public class EstablecimientoController {

    private static final Logger logger = LoggerFactory.getLogger(EstablecimientoController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private EstablecimientoService establecimientoService;

    @GetMapping
    public String listarEstablecimientos(
            @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable,
            Model model, Locale locale, Principal principal) {

        logger.info("Listando establecimientos page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        try {

            Page<EstablecimientoDTO> listEstablecimientosDTOs = establecimientoService.list(pageable, principal.getName());

            logger.info("Se han cargado {} establecimientos en la página {}.",
                    listEstablecimientosDTOs.getNumberOfElements(), listEstablecimientosDTOs.getNumber());

            model.addAttribute("page", listEstablecimientosDTOs);

            String sortParam = "nombre,asc";
            if (listEstablecimientosDTOs.getSort().isSorted()) {
                Sort.Order order = listEstablecimientosDTOs.getSort().iterator().next();
                sortParam = order.getProperty() + "," + order.getDirection().name().toLowerCase();
            }
            model.addAttribute("sortParam", sortParam);
        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al listar los establecimientos: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", messageSource.getMessage("msg.establecimiento-controller.list.error", null, locale));
            model.addAttribute("page", Page.empty(pageable));
            model.addAttribute("sortParam", "nombre,asc");
        }
        return "views/establecimiento/establecimiento-list";
    }

    @GetMapping("/new")
    public String mostrarFormularioNuevo(Model model, Principal principal) {
        logger.info("Mostrando formulario para nuevo establecimiento.");
        model.addAttribute("establecimiento", new EstablecimientoCrearDTO());
        return "views/establecimiento/establecimiento-form";
    }

    @GetMapping("/edit")
    public String mostrarFormularioEditar(@RequestParam("id") Long id,
                               Model model,
                               RedirectAttributes redirectAttributes,
                               Locale locale, Principal principal) {

        logger.info("Mostrando formulario de edición para el establecimiento con ID {}", id);

        try {

            EstablecimientoActualizarDTO establecimientoDTO = establecimientoService.obtenerParaEditar(id, principal.getName());

            model.addAttribute("establecimiento", establecimientoDTO);
            return "views/establecimiento/establecimiento-form";

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el establecimiento con ID {}", id);
            String msg = messageSource.getMessage("msg.establecimiento-controller.edit.notfound", new Object[]{id}, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/establecimientos";

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al obtener el establecimiento con ID {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.establecimiento-controller.edit.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/establecimientos";
        }
    }

    @PostMapping("/insert")
    public String insertarEstablecimiento(@Valid @ModelAttribute("establecimiento") EstablecimientoCrearDTO establecimientoDTO,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Locale locale, Principal principal) {

        logger.info("Insertando nuevo establecimiento con código {}", establecimientoDTO.getDireccion());

        try {

            if (result.hasErrors()) {
                return "views/establecimiento/establecimiento-form";
            }

            establecimientoService.create(establecimientoDTO, principal.getName());

            logger.info("Establecimiento {} insertada con éxito.", establecimientoDTO.getDireccion());
            return "redirect:/establecimientos";

        } catch (RecursoDuplicadoException ex) {

            logger.warn("El código de el establecimiento {} ya existe.", establecimientoDTO.getDireccion());
            String errorMessage = messageSource.getMessage("msg.establecimiento-controller.insert.addressExist", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/establecimientos/new";

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al insertar el establecimiento {}: {}", establecimientoDTO.getDireccion(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.establecimiento-controller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/establecimientos/new";
        }
    }

    @PostMapping("/update")
    public String actualizarEstablecimiento(@Valid @ModelAttribute("establecimiento") EstablecimientoActualizarDTO establecimientoDTO,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Locale locale, Principal principal) {

        logger.info("Actualizando establecimiento con ID {}", establecimientoDTO.getId());
        try {

            if (result.hasErrors()) {
                return "views/establecimiento/establecimiento-form";
            }

            establecimientoService.update(establecimientoDTO, principal.getName());

            logger.info("Establecimiento con ID {} actualizada con éxito.", establecimientoDTO.getId());
            return "redirect:/establecimientos";
        } catch (RecursoDuplicadoException ex) {
            logger.warn("El código de el establecimiento {} ya existe para otra establecimiento.", establecimientoDTO.getDireccion());
            String errorMessage = messageSource.getMessage("msg.establecimiento-controller.update.addressExist", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/establecimientos/edit?id=" + establecimientoDTO.getId();
        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el establecimiento con ID {}", establecimientoDTO.getId());
            String notFound = messageSource.getMessage("msg.establecimiento-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", notFound);
            return "redirect:/establecimientos";
        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al actualizar el establecimiento con ID {}: {}", establecimientoDTO.getId(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.establecimiento-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/establecimientos/edit?id=" + establecimientoDTO.getId();
        }
    }

    @PostMapping("/delete")
    public String eliminarEstablecimiento(@RequestParam("id") Long id,
                               RedirectAttributes redirectAttributes,
                               Locale locale, Principal principal) {

        logger.info("Eliminando establecimiento con ID {}", id);

        try {

            establecimientoService.delete(id, principal.getName());

            logger.info("Establecimiento con ID {} eliminada con éxito.", id);
            return "redirect:/establecimientos";

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el establecimiento con ID {}", id);
            String notFound = messageSource.getMessage("msg.establecimiento-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", notFound);
            return "redirect:/establecimientos";

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al eliminar el establecimiento con ID {}: {}", id, e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.establecimiento-controller.delete.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/establecimientos";
        }
    }

    @GetMapping("/detail")
    public String mostrarDetalle(@RequestParam("id") Long id,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale, Principal principal) {

        logger.info("Mostrando detalle de el establecimiento con ID {}", id);

        try {

            EstablecimientoDetalleDTO establecimientoDTO = establecimientoService.obtenerDetalle(id, principal.getName());

            model.addAttribute("establecimiento", establecimientoDTO);
            return "views/establecimiento/establecimiento-detail";

        } catch (RecursoNoEncontradoException ex) {
            String msg = messageSource.getMessage("msg.establecimiento-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/establecimientos";

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al obtener el detalle de el establecimiento {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.establecimiento-controller.detail.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/establecimientos";
        }
    }

}
