package com.medicare.citas.repository;
import com.medicare.citas.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    public Optional<Usuario> findByEmailAndActivoTrue(String email);

    public Optional<Usuario> findByEmail(String email);

    public List<Usuario> findByActivoTrue();

    public List<Usuario> findByRolNombreAndActivoTrue(String nombreRol);

    public boolean existsByEmail(String email);
}
