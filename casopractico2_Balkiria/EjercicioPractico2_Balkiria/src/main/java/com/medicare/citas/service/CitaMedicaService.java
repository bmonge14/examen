package com.medicare.citas.service;
import com.medicare.citas.domain.CitaMedica;
import com.medicare.citas.domain.Especialidad;
import com.medicare.citas.domain.EstadoCita;
import com.medicare.citas.domain.Usuario;
import com.medicare.citas.repository.CitaMedicaRepository;
import com.medicare.citas.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CitaMedicaService {

    private final CitaMedicaRepository citaMedicaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CorreoService correoService;

    public CitaMedicaService(CitaMedicaRepository citaMedicaRepository,
            UsuarioRepository usuarioRepository,
            CorreoService correoService) {
        this.citaMedicaRepository = citaMedicaRepository;
        this.usuarioRepository = usuarioRepository;
        this.correoService = correoService;
    }

    @Transactional(readOnly = true)
    public List<CitaMedica> getCitas() {
        return citaMedicaRepository.findAllByOrderByFechaHoraDesc();
    }

    @Transactional(readOnly = true)
    public Optional<CitaMedica> getCita(Long idCita) {
        return citaMedicaRepository.findById(idCita);
    }

    @Transactional(readOnly = true)
    public List<Usuario> getPacientes() {
        return usuarioRepository.findByRolNombreAndActivoTrue("PACIENTE");
    }

    @Transactional
    public void save(CitaMedica citaMedica, String emailPaciente) {
        Usuario paciente = usuarioRepository.findByEmailAndActivoTrue(emailPaciente)
                .orElseThrow(() -> new IllegalArgumentException(
                "No se encontró el paciente autenticado"));

        if (!"PACIENTE".equals(paciente.getRol().getNombre())) {
            throw new IllegalArgumentException("El usuario autenticado no es un paciente.");
        }

        validarFecha(citaMedica.getFechaHora());

        if (citaMedicaRepository.existsByPacienteIdUsuarioAndFechaHora(
                paciente.getIdUsuario(), citaMedica.getFechaHora())) {
            throw new IllegalStateException(
                    "Ya tiene una cita registrada en esa fecha y hora!");
        }

        citaMedica.setIdCita(null);
        citaMedica.setPaciente(paciente);
        citaMedica.setEstado(EstadoCita.PROGRAMADA);
        citaMedicaRepository.save(citaMedica);

        enviarCorreoCita(citaMedica);
    }

    @Transactional
    public void saveAdmin(CitaMedica citaMedica) {
        if (citaMedica.getPaciente() == null
                || citaMedica.getPaciente().getIdUsuario() == null) {
            throw new IllegalArgumentException("Debe seleccionar un paciente.");
        }

        validarFecha(citaMedica.getFechaHora());

        boolean horarioRepetido;
        if (citaMedica.getIdCita() == null) {
            horarioRepetido = citaMedicaRepository
                    .existsByPacienteIdUsuarioAndFechaHora(
                            citaMedica.getPaciente().getIdUsuario(),
                            citaMedica.getFechaHora());
        } else {
            horarioRepetido = citaMedicaRepository
                    .existsByPacienteIdUsuarioAndFechaHoraAndIdCitaNot(
                            citaMedica.getPaciente().getIdUsuario(),
                            citaMedica.getFechaHora(), citaMedica.getIdCita());
        }

        if (horarioRepetido) {
            throw new IllegalStateException(
                    "El paciente ya tiene una cita en esa fecha y hora");
        }

        Usuario paciente = usuarioRepository.findById(
                citaMedica.getPaciente().getIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException(
                "El paciente seleccionado no existe."));

        if (!"PACIENTE".equals(paciente.getRol().getNombre())) {
            throw new IllegalArgumentException("El usuario seleccionado no es un paciente.");
        }

        citaMedica.setPaciente(paciente);
        if (citaMedica.getEstado() == null) {
            citaMedica.setEstado(EstadoCita.PROGRAMADA);
        }
        citaMedicaRepository.save(citaMedica);
    }

    private void validarFecha(LocalDateTime fechaHora) {
        if (fechaHora == null || !fechaHora.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "La fecha y hora de la cita debe ser futura.");
        }
    }

    private void enviarCorreoCita(CitaMedica citaMedica) {
        try {
            correoService.enviarCorreoHtml(
                    citaMedica.getPaciente().getEmail(),
                    "Cita registrada en MediCare",
                    "Su cita de " + citaMedica.getEspecialidad()
                    + " fue registrada para " + citaMedica.getFechaHora() + ".");
        } catch (Exception e) {
            // La cita queda registrada aunque no se pueda enviar el correo.
        }
    }

    @Transactional(readOnly = true)
    public List<CitaMedica> getCitasPaciente(String emailPaciente) {
        Usuario paciente = usuarioRepository.findByEmailAndActivoTrue(emailPaciente)
                .orElseThrow(() -> new IllegalArgumentException(
                "El paciente no existe."));
        return citaMedicaRepository.findByPacienteIdUsuarioOrderByFechaHoraDesc(
                paciente.getIdUsuario());
    }

    @Transactional(readOnly = true)
    public List<CitaMedica> getCitasProgramadas() {
        return citaMedicaRepository.findByEstadoOrderByFechaHoraAsc(
                EstadoCita.PROGRAMADA);
    }

    @Transactional
    public void cambiarEstado(Long idCita, EstadoCita estado) {
        if (estado == null || estado == EstadoCita.PROGRAMADA) {
            throw new IllegalArgumentException("Seleccione COMPLETADA o CANCELADA.");
        }

        CitaMedica citaMedica = citaMedicaRepository.findById(idCita)
                .orElseThrow(() -> new IllegalArgumentException(
                "La cita no existe."));
        citaMedica.setEstado(estado);
        citaMedicaRepository.save(citaMedica);
    }

    @Transactional
    public void delete(Long idCita) {
        if (!citaMedicaRepository.existsById(idCita)) {
            throw new IllegalArgumentException("La cita no existe.");
        }
        citaMedicaRepository.deleteById(idCita);
    }

    @Transactional(readOnly = true)
    public List<CitaMedica> consultaPacienteEstado(
            Long pacienteId, EstadoCita estado) {
        return citaMedicaRepository.buscarCitasPacienteEstado(
                pacienteId, estado);
    }

    @Transactional(readOnly = true)
    public Long consultaEspecialidadRango(Especialidad especialidad,
            LocalDateTime inicio, LocalDateTime fin) {
        return citaMedicaRepository.contarCitasEspecialidadRango(
                especialidad, inicio, fin);
    }
}
