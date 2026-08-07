package com.medicare.citas.controller;

import com.medicare.citas.domain.Rol;
import com.medicare.citas.domain.Usuario;
import com.medicare.citas.service.RolService;
import com.medicare.citas.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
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
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final RolService rolService;
    private final MessageSource messageSource;

    public UsuarioController(UsuarioService usuarioService,
            RolService rolService, MessageSource messageSource) {
        this.usuarioService = usuarioService;
        this.rolService = rolService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios(false);
        model.addAttribute("usuarios", usuarios);
        Usuario usuario = new Usuario();
        usuario.setRol(new Rol());
        usuario.setActivo(true);
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolService.getRoles());
        model.addAttribute("totalUsuarios", usuarios.size());
        return "/usuario/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (usuario.getRol() == null || usuario.getRol().getIdRol() == null) {
            bindingResult.rejectValue("rol", "usuario.rol",
                    "Debe seleccionar un rol.");
        }
        if (usuario.getIdUsuario() == null
                && (usuario.getPassword() == null
                || usuario.getPassword().isBlank())) {
            bindingResult.rejectValue("password", "usuario.password",
                    "La contraseña es obligatoria.");
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("formulario.error", null,
                            Locale.getDefault()));
            if (usuario.getIdUsuario() == null) {
                return "redirect:/usuario/listado";
            }
            return "redirect:/usuario/modificar/" + usuario.getIdUsuario();
        }

        try {
            usuarioService.save(usuario, true);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("mensaje.actualizado", null,
                            Locale.getDefault()));
        } catch (DataIntegrityViolationException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuario/listado";
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(@PathVariable("idUsuario") Long idUsuario,
            Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioService.getUsuario(idUsuario);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.no.existe", null,
                            Locale.getDefault()));
            return "redirect:/usuario/listado";
        }
        Usuario usuario = usuarioOpt.get();
        usuario.setPassword("");
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolService.getRoles());
        return "/usuario/modifica";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Long idUsuario,
            RedirectAttributes redirectAttributes) {
        try {
            usuarioService.delete(idUsuario);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("mensaje.eliminado", null,
                            Locale.getDefault()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuario/listado";
    }
}
