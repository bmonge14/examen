package com.medicare.citas.controller;

import com.medicare.citas.domain.CitaMedica;
import com.medicare.citas.domain.Especialidad;
import com.medicare.citas.domain.EstadoCita;
import com.medicare.citas.domain.Usuario;
import com.medicare.citas.service.CitaMedicaService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cita")
public class CitaMedicaController {

    private final CitaMedicaService citaMedicaService;
    private final MessageSource messageSource;

    public CitaMedicaController(CitaMedicaService citaMedicaService,
            MessageSource messageSource) {
        this.citaMedicaService = citaMedicaService;
        this.messageSource = messageSource;
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("citaMedica", new CitaMedica());
        model.addAttribute("especialidades", Especialidad.values());
        return "/cita/nueva";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid CitaMedica citaMedica,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("especialidades", Especialidad.values());
            return "/cita/nueva";
        }

        try {
            citaMedicaService.save(citaMedica, principal.getName());
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("cita.registrada", null,
                            Locale.getDefault()));
            return "redirect:/cita/misCitas";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("especialidades", Especialidad.values());
            model.addAttribute("error", e.getMessage());
            return "/cita/nueva";
        }
    }

    @GetMapping("/misCitas")
    public String misCitas(Principal principal, Model model) {
        model.addAttribute("citas",
                citaMedicaService.getCitasPaciente(principal.getName()));
        return "/cita/mis_citas";
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var citas = citaMedicaService.getCitas();
        CitaMedica citaMedica = new CitaMedica();
        citaMedica.setPaciente(new Usuario());
        citaMedica.setEstado(EstadoCita.PROGRAMADA);
        model.addAttribute("citas", citas);
        model.addAttribute("citaMedica", citaMedica);
        model.addAttribute("pacientes", citaMedicaService.getPacientes());
        model.addAttribute("especialidades", Especialidad.values());
        model.addAttribute("estados", EstadoCita.values());
        model.addAttribute("totalCitas", citas.size());
        return "/cita/listado";
    }

    @PostMapping("/guardarAdmin")
    public String guardarAdmin(@Valid CitaMedica citaMedica,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("formulario.error", null,
                            Locale.getDefault()));
            if (citaMedica.getIdCita() == null) {
                return "redirect:/cita/listado";
            }
            return "redirect:/cita/modificar/" + citaMedica.getIdCita();
        }

        try {
            citaMedicaService.saveAdmin(citaMedica);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("mensaje.actualizado", null,
                            Locale.getDefault()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cita/listado";
    }

    @GetMapping("/modificar/{idCita}")
    public String modificar(@PathVariable("idCita") Long idCita,
            Model model, RedirectAttributes redirectAttributes) {
        Optional<CitaMedica> citaOpt = citaMedicaService.getCita(idCita);
        if (citaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("cita.no.existe", null,
                            Locale.getDefault()));
            return "redirect:/cita/listado";
        }
        model.addAttribute("citaMedica", citaOpt.get());
        model.addAttribute("pacientes", citaMedicaService.getPacientes());
        model.addAttribute("especialidades", Especialidad.values());
        model.addAttribute("estados", EstadoCita.values());
        return "/cita/modifica";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Long idCita,
            RedirectAttributes redirectAttributes) {
        try {
            citaMedicaService.delete(idCita);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("mensaje.eliminado", null,
                            Locale.getDefault()));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cita/listado";
    }

    @GetMapping("/programadas")
    public String programadas(Model model) {
        model.addAttribute("citas", citaMedicaService.getCitasProgramadas());
        return "/cita/programadas";
    }

    @PostMapping("/cambiarEstado")
    public String cambiarEstado(@RequestParam Long idCita,
            @RequestParam EstadoCita estado,
            RedirectAttributes redirectAttributes) {
        try {
            citaMedicaService.cambiarEstado(idCita, estado);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("cita.estado.actualizado", null,
                            Locale.getDefault()));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cita/programadas";
    }
}
