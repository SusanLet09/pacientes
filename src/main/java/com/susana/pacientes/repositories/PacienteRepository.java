package com.susana.pacientes.repositories;

import com.susana.pacientes.entities.Paciente;
import com.susana.pacientes.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    boolean existsByEmailIgnoreCaseAndEstadoRegistro(
            String email,
            EstadoRegistro estado
    );

    boolean existsByTelefonoIgnoreCaseAndEstadoRegistro(
            String telefono,
            EstadoRegistro estado
    );

    boolean existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
            String email,
            EstadoRegistro estado,
            Long id
    );

    boolean existsByTelefonoIgnoreCaseAndEstadoRegistroAndIdNot(
            String telefono,
            EstadoRegistro estado,
            Long id
    );

    List<Paciente> findByEstadoRegistro(EstadoRegistro estado);
}
