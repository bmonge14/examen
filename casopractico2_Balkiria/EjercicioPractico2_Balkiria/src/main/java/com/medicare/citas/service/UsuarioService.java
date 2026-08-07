package com.medicare.citas.service;
import com.medicare.citas.domain.Rol;
import com.medicare.citas.domain.Usuario;
import com.medicare.citas.repository.RolRepository;
import com.medicare.citas.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoService correoService;

    public UsuarioService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            CorreoService correoService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.correoService = correoService;
    }

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios(boolean activo) {
        if (activo) {
            return usuarioRepository.findByActivoTrue();
        }
        return usuarioRepository.findAll();
    }
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Long idUsuario) {
        return usuarioRepository.findById(idUsuario);}

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Transactional
    public void save(Usuario usuario, boolean encriptaClave) {
        Optional<Usuario> usuarioCorreo = usuarioRepository.findByEmail(usuario.getEmail());
        if (usuarioCorreo.isPresent()
                && (usuario.getIdUsuario() == null
                || !usuarioCorreo.get().getIdUsuario().equals(usuario.getIdUsuario()))) {
            throw new DataIntegrityViolationException("El correo ya está registrado.");
        }

        if (usuario.getRol() == null || usuario.getRol().getIdRol() == null) {
            throw new IllegalArgumentException("Debe seleccionar un rol.");
        }

        Rol rol = rolRepository.findById(usuario.getRol().getIdRol())
                .orElseThrow(() -> new IllegalArgumentException("El rol seleccionado no existe."));
        usuario.setRol(rol);

        if (usuario.getIdUsuario() != null) {
            Usuario usuarioActual = usuarioRepository.findById(usuario.getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));
            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                usuario.setPassword(usuarioActual.getPassword());
            }
        }

        if (encriptaClave && usuario.getPassword() != null
                && !usuario.getPassword().isBlank()
                && !usuario.getPassword().startsWith("$2")) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }

        usuarioRepository.save(usuario);
    }
    @Transactional
    public void registrarPaciente(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new DataIntegrityViolationException("El correo ya está registrado.");
        }

        Rol rolPaciente = rolRepository.findByNombre("PACIENTE")
                .orElseThrow(() -> new IllegalStateException("El rol PACIENTE no existe."));

        usuario.setIdUsuario(null);
        usuario.setRol(rolPaciente);
        usuario.setActivo(true);
        save(usuario, true);

        try {
            correoService.enviarCorreoHtml(usuario.getEmail(),
                    "Registro MediCare",
                    "Hola " + usuario.getNombre()
                    + ", su cuenta de paciente fue registrada correctamente.");
        } catch (Exception e) {
            // El usuario queda registrado aunque no se pueda enviar el correo.
        }
    }

    @Transactional
    public void delete(Long idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new IllegalArgumentException("El usuario no existe.");
        }
        try {
            usuarioRepository.deleteById(idUsuario);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el usuario porque tiene citas asociadas.", e);
        }
    }
}
