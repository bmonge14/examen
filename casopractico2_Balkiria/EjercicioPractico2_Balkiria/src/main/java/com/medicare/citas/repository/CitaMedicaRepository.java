package com.medicare.citas.repository;

import com.medicare.citas.domain.CitaMedica;
import com.medicare.citas.domain.Especialidad;
import com.medicare.citas.domain.EstadoCita;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CitaMedicaRepository extends JpaRepository<CitaMedica, Long> {

    public boolean existsByPacienteIdUsuarioAndFechaHora(
            Long idPaciente, LocalDateTime fechaHora);

    public boolean existsByPacienteIdUsuarioAndFechaHoraAndIdCitaNot(
            Long idPaciente, LocalDateTime fechaHora, Long idCita);

    public List<CitaMedica> findByPacienteIdUsuarioOrderByFechaHoraDesc(
            Long idPaciente);

    public List<CitaMedica> findByEstadoOrderByFechaHoraAsc(EstadoCita estado);

    public List<CitaMedica> findAllByOrderByFechaHoraDesc();

    @Query("SELECT c FROM CitaMedica c WHERE c.paciente.idUsuario = :pacienteId AND c.estado = :estado")
    public List<CitaMedica> buscarCitasPacienteEstado(
            @Param("pacienteId") Long pacienteId,
            @Param("estado") EstadoCita estado);

    @Query("SELECT COUNT(c) FROM CitaMedica c WHERE c.especialidad = :especialidad AND c.fechaHora BETWEEN :inicio AND :fin")
    public Long contarCitasEspecialidadRango(
            @Param("especialidad") Especialidad especialidad,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
}
