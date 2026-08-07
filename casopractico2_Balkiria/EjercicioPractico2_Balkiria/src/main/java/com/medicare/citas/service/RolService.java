package com.medicare.citas.service;

import com.medicare.citas.domain.Rol;
import com.medicare.citas.repository.RolRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Rol> getRol(Long idRol) {
        return rolRepository.findById(idRol);
    }

    @Transactional
    public void save(Rol rol) {
        rol.setNombre(rol.getNombre().toUpperCase());
        rolRepository.save(rol);
    }

    @Transactional
    public void delete(Long idRol) {
        if (!rolRepository.existsById(idRol)) {
            throw new IllegalArgumentException("El rol no existe.");
        }
        try {
            rolRepository.deleteById(idRol);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el rol porque tiene usuarios asociados.", e);
        }
    }
}
