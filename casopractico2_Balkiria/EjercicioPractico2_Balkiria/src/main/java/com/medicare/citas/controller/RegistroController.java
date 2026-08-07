package com.medicare.citas.controller;

import com.medicare.citas.domain.Usuario;
import com.medicare.citas.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public RegistroController(UsuarioService usuarioService,
            MessageSource messageSource) {
        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "/registro/nuevo";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            bindingResult.rejectValue("password", "usuario.password",
                    "La contraseña es obligatoria.");
        }

        if (bindingResult.hasErrors()) {
            return "/registro/nuevo";
        }

        try {
            usuarioService.registrarPaciente(usuario);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("registro.exito", null,
                            Locale.getDefault()));
            return "redirect:/login";
        } catch (DataIntegrityViolationException e) {
            bindingResult.rejectValue("email", "usuario.correo.duplicado",
                    messageSource.getMessage("usuario.correo.duplicado", null,
                            Locale.getDefault()));
            return "/registro/nuevo";
        }
    }
}
