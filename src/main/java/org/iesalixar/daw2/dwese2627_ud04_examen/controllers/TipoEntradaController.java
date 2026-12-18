package org.iesalixar.daw2.dwese2627_ud04_examen.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.AccessDeniedException;
import java.security.Principal;
import jakarta.validation.Valid;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.TipoEntradaCrearDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.TipoEntradaDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.TipoEntradaDetalleDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.TipoEntradaActualizarDTO;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoDuplicadoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.exceptions.RecursoNoEncontradoException;
import org.iesalixar.daw2.dwese2627_ud04_examen.entities.TipoEntrada;
import org.iesalixar.daw2.dwese2627_ud04_examen.services.TipoEntradaService;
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
@RequestMapping("/tipos-entrada")
public class TipoEntradaController {

    private static final Logger logger = LoggerFactory.getLogger(TipoEntradaController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private TipoEntradaService tipoEntradaService;

    @GetMapping
    public String listarTiposEntrada(
            @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable,
            Model model,
            Locale locale, Principal principal) {

        logger.info("Listando tipos de entrada page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        try {
            Page<TipoEntradaDTO> listTiposEntradaDTOs = tipoEntradaService.list(pageable, principal.getName());

            logger.info("Se han cargado {} tipos de entrada en la página {}.",
                    listTiposEntradaDTOs.getNumberOfElements(), listTiposEntradaDTOs.getNumber());

            model.addAttribute("page", listTiposEntradaDTOs);

            String sortParam = "nombre,asc";
            if (listTiposEntradaDTOs.getSort().isSorted()) {
                Sort.Order order = listTiposEntradaDTOs.getSort().iterator().next();
                sortParam = order.getProperty() + "," + order.getDirection().name().toLowerCase();
            }
            model.addAttribute("sortParam", sortParam);

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al listar los tipos de entrada: {}", e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.tipo-entrada-controller.list.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
            model.addAttribute("page", Page.empty(pageable));
            model.addAttribute("sortParam", "nombre,asc");
        }

        return "views/tipo-entrada/tipo-entrada-list";
    }

    @GetMapping("/new")
    public String mostrarFormularioNuevo(Model model, Locale locale, Principal principal) {
        logger.info("Mostrando formulario para nuevo tipo de entrada.");
        try {
            model.addAttribute("tipoEntrada", new TipoEntradaCrearDTO());
            model.addAttribute("listarEstablecimientos", tipoEntradaService.listarEstablecimientosParaSelect(principal.getName()));
        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al cargar los establecimientos para el formulario de tipo de entrada: {}", e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.tipo-entrada-controller.edit.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
        }
        return "views/tipo-entrada/tipo-entrada-form";
    }

    @GetMapping("/edit")
    public String mostrarFormularioEditar(@RequestParam("id") Long id,
                               Model model,
                               RedirectAttributes ra,
                               Locale locale, Principal principal) {

        logger.info("Mostrando formulario de edición para el tipo de entrada con ID {}", id);

        try {
            TipoEntradaActualizarDTO tipoEntradaDTO = tipoEntradaService.obtenerParaEditar(id, principal.getName());
            model.addAttribute("tipoEntrada", tipoEntradaDTO);
            model.addAttribute("listarEstablecimientos", tipoEntradaService.listarEstablecimientosParaSelect(principal.getName()));
            return "views/tipo-entrada/tipo-entrada-form";

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el tipo de entrada con ID {}", id);
            String msg = messageSource.getMessage("msg.tipo-entrada-controller.edit.notfound", null, locale);
            ra.addFlashAttribute("errorMessage", msg);
            return "redirect:/tipos-entrada";

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al obtener el tipo de entrada con ID {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.tipo-entrada-controller.edit.error", null, locale);
            ra.addFlashAttribute("errorMessage", msg);
            return "redirect:/tipos-entrada";
        }
    }

    @PostMapping("/insert")
    public String insertarTipoEntrada(@Valid @ModelAttribute("tipoEntrada") TipoEntradaCrearDTO tipoEntradaDTO,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model,
                                 Locale locale, Principal principal) {

        logger.info("Insertando nuevo tipo de entrada con código {}", tipoEntradaDTO.getNumero());

        try {
            if (result.hasErrors()) {

                model.addAttribute("listarEstablecimientos", tipoEntradaService.listarEstablecimientosParaSelect(principal.getName()));
                return "views/tipo-entrada/tipo-entrada-form";
            }

            tipoEntradaService.create(tipoEntradaDTO, principal.getName());
            logger.info("Tipo de entrada {} insertada con éxito.", tipoEntradaDTO.getNumero());
            return "redirect:/tipos-entrada";

        } catch (RecursoDuplicadoException ex) {
            logger.warn("El código de el tipo de entrada {} ya existe.", tipoEntradaDTO.getNumero());
            String errorMessage = messageSource.getMessage("msg.tipo-entrada-controller.insert.numberExist", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/tipos-entrada/new";

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al insertar el tipo de entrada {}: {}", tipoEntradaDTO.getNumero(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.tipo-entrada-controller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/tipos-entrada/new";
        }
    }

    @PostMapping("/update")
    public String actualizarTipoEntrada(@Valid @ModelAttribute("tipoEntrada") TipoEntradaActualizarDTO tipoEntradaDTO,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model,
                                 Locale locale, Principal principal) {

        logger.info("Actualizando tipo de entrada con ID {}", tipoEntradaDTO.getId());

        try {
            if (result.hasErrors()) {
                model.addAttribute("listarEstablecimientos", tipoEntradaService.listarEstablecimientosParaSelect(principal.getName()));
                return "views/tipo-entrada/tipo-entrada-form";
            }

            tipoEntradaService.update(tipoEntradaDTO, principal.getName());
            logger.info("Tipo de entrada con ID {} actualizada con éxito.", tipoEntradaDTO.getId());
            return "redirect:/tipos-entrada";

        } catch (RecursoDuplicadoException ex) {
            logger.warn("El código de el tipo de entrada {} ya existe para otro tipo de entrada.", tipoEntradaDTO.getNumero());
            String errorMessage = messageSource.getMessage("msg.tipo-entrada-controller.update.numberExist", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/tipos-entrada/edit?id=" + tipoEntradaDTO.getId();

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el tipo de entrada con ID {}", tipoEntradaDTO.getId());
            String notFound = messageSource.getMessage("msg.tipo-entrada-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", notFound);
            return "redirect:/tipos-entrada";

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al actualizar el tipo de entrada con ID {}: {}", tipoEntradaDTO.getId(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.tipo-entrada-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/tipos-entrada/edit?id=" + tipoEntradaDTO.getId();
        }
    }

    @PostMapping("/delete")
    public String eliminarTipoEntrada(@RequestParam("id") Long id,
                                 RedirectAttributes redirectAttributes,
                                 Locale locale, Principal principal) {

        logger.info("Eliminando tipo de entrada con ID {}", id);

        try {
            tipoEntradaService.delete(id, principal.getName());
            logger.info("Tipo de entrada con ID {} eliminada con éxito.", id);
            return "redirect:/tipos-entrada";

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el tipo de entrada con ID {}", id);
            String notFound = messageSource.getMessage("msg.tipo-entrada-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", notFound);
            return "redirect:/tipos-entrada";

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al eliminar el tipo de entrada con ID {}: {}", id, e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.tipo-entrada-controller.delete.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/tipos-entrada";
        }
    }

    @GetMapping("/detail")
    public String mostrarDetalle(@RequestParam("id") Long id,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale, Principal principal) {

        logger.info("Mostrando detalle de el tipo de entrada con ID {}", id);

        try {
            TipoEntradaDetalleDTO tipoEntradaDTO = tipoEntradaService.obtenerDetalle(id, principal.getName());
            model.addAttribute("tipoEntrada", tipoEntradaDTO);
            return "views/tipo-entrada/tipo-entrada-detail";

        } catch (RecursoNoEncontradoException ex) {
            logger.warn("No se encontró el tipo de entrada con ID {}", id);
            String msg = messageSource.getMessage("msg.tipo-entrada-controller.detail.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/tipos-entrada";

        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception e) {
            logger.error("Error al obtener el detalle de el tipo de entrada {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.tipo-entrada-controller.detail.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/tipos-entrada";
        }
    }

}
