package com.medicare.citas.controller;

import com.medicare.citas.domain.Especialidad;
import com.medicare.citas.domain.EstadoCita;
import com.medicare.citas.service.CitaMedicaService;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final CitaMedicaService citaMedicaService;

    public DashboardController(CitaMedicaService citaMedicaService) {
        this.citaMedicaService = citaMedicaService;
    }

    @GetMapping("/listado")
    public String listado(
            @RequestParam(required = false) Long pacienteId,
            @RequestParam(required = false) EstadoCita estado,
            @RequestParam(required = false) Especialidad especialidad,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime inicio,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fin,
            Model model) {

        model.addAttribute("pacientes", citaMedicaService.getPacientes());
        model.addAttribute("estados", EstadoCita.values());
        model.addAttribute("especialidades", Especialidad.values());

        if (pacienteId != null && estado != null) {
            model.addAttribute("resultadoPaciente",
                    citaMedicaService.consultaPacienteEstado(
                            pacienteId, estado));
        }

        if (especialidad != null && inicio != null && fin != null) {
            model.addAttribute("conteoEspecialidad",
                    citaMedicaService.consultaEspecialidadRango(
                            especialidad, inicio, fin));
        }

        return "/dashboard/listado";
    }
}
