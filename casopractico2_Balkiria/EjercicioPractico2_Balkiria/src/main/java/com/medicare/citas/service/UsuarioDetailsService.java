package com.medicare.citas.service;

import com.medicare.citas.domain.Usuario;
import com.medicare.citas.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import java.util.HashSet;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userDetailsService")
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final HttpSession session;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository,
            HttpSession session) {
        this.usuarioRepository = usuarioRepository;
        this.session = session;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByEmailAndActivoTrue(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                "Usuario no encontrado: " + email));

        session.setAttribute("nombreUsuario", usuario.getNombre());

        var roles = new HashSet<SimpleGrantedAuthority>();
        roles.add(new SimpleGrantedAuthority(
                "ROLE_" + usuario.getRol().getNombre()));

        return new User(usuario.getEmail(), usuario.getPassword(), roles);
    }
}
