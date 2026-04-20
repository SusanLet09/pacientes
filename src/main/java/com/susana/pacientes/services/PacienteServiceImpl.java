package com.susana.pacientes.services;


import com.susana.pacientes.dto.PacienteRequest;
import com.susana.pacientes.dto.PacienteResponse;
import com.susana.pacientes.entities.Paciente;
import com.susana.pacientes.enums.EstadoRegistro;
import com.susana.pacientes.exceptions.RecursoNoEncontradoExceptions;
import com.susana.pacientes.mappers.PacienteMapper;
import com.susana.pacientes.repositories.PacienteRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j

public class PacienteServiceImpl implements PacienteService{

    private final PacienteRepository pacienteRepository;

    private final PacienteMapper pacienteMapper;


    @Override
    public List<PacienteResponse> listar() {
        return pacienteRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO)
                .stream()
                .map(pacienteMapper::entidadAResponse)
                .toList();
    }

    @Override
    public PacienteResponse obtenerPorId(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
        .filter(p-> p.getEstadoRegistro() == EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoExceptions(" Paciente No encontrado"));


        return pacienteMapper.entidadAResponse(paciente);
    }


    @Override
    public PacienteResponse registrar(PacienteRequest request) {

        log.info("Registrando nuevo paciente...");

        validarEmailUnico(request.email());
        validarTelefonoUnico(request.telefono());

        Paciente paciente = pacienteMapper.requestAEntidad(request);


        paciente.setImc(calcularImc(request.peso(), request.estatura()));
        paciente.setNumExpediente(generarExpediente(request.telefono()));
        paciente.setEstadoRegistro(EstadoRegistro.ACTIVO);

        Paciente guardado = pacienteRepository.save(paciente);

        log.info("Nuevo paciente {} registrado", guardado.getNombre());

        return pacienteMapper.entidadAResponse(guardado);
    }

    @Override
    public PacienteResponse actualizar(PacienteRequest request, Long id) {

        Paciente paciente = obtenerPaciente(id);

        if (paciente.getEstadoRegistro() == EstadoRegistro.ELIMINADO) {
            throw new IllegalArgumentException(
                    "No se puede actualizar un paciente eliminado"
            );
        }

        validarCambiosUnicos(request, id);

        paciente.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.peso(),
                request.estatura(),
                request.email().toLowerCase(),
                request.telefono(),
                request.direccion(),
               paciente.getEstadoRegistro()
        );

        paciente.setImc(calcularImc(request.peso(), request.estatura()));
        paciente.setNumExpediente(generarExpediente(request.telefono()));

        Paciente actualizado = pacienteRepository.save(paciente);

        log.info("Paciente {} actualizado correctamente",
                actualizado.getNombre());

        return pacienteMapper.entidadAResponse(actualizado);

    }


    @Override
    public void eliminar(Long id) {

        Paciente paciente = obtenerPaciente(id);

        if(paciente.getEstadoRegistro()== EstadoRegistro.ELIMINADO){
            throw  new IllegalArgumentException("El paciente ya esta eliminado");

        }
        paciente.setEstadoRegistro(EstadoRegistro.ELIMINADO);
        pacienteRepository.delete(paciente);
        log.info("El paciente con el id {} eliminado", id);



    }

    private void validadEmailUnico(String email){
        if(pacienteRepository.existsByEmailIgnoreCaseAndEstadoRegistro(email, EstadoRegistro.ACTIVO))
            throw new IllegalArgumentException("Ya existe un maestro registrado con el email:" + email);

    }
    private void validadTelefonoUnico(String telefono){
        if(pacienteRepository.existsByTelefonoIgnoreCaseAndEstadoRegistro(telefono, EstadoRegistro.ACTIVO))
            throw new IllegalArgumentException("Ya existe un maestro registrado con el telefono:" + telefono);
    }

    private BigDecimal calcularImc(BigDecimal peso, BigDecimal estatura){
        return peso.divide(estatura.multiply(estatura), 2, RoundingMode.HALF_UP);
    }

    private String generarExpediente(String telefono){
        String ultimos4 = telefono.substring(telefono.length() - 4);
        long tiempo = System.currentTimeMillis() % 1000000;

        return "PAC" + ultimos4 + tiempo;


    }
    private Paciente obtenerPaciente (Long id){
        return pacienteRepository.findById(id)
                .orElseThrow(()-> new RecursoNoEncontradoExceptions("Paciente no encontrado"));
    }
    private void validarEmailUnico(String email) {

        log.info("Validando email único...");

        if (pacienteRepository
                .existsByEmailIgnoreCaseAndEstadoRegistro(
                        email,
                        EstadoRegistro.ACTIVO
                )) {

            throw new IllegalArgumentException(
                    "Ya existe un paciente registrado con el email: " + email
            );
        }
    }

    private void validarTelefonoUnico(String telefono) {

        log.info("Validando teléfono único...");

        if (pacienteRepository
                .existsByTelefonoIgnoreCaseAndEstadoRegistro(
                        telefono,
                        EstadoRegistro.ACTIVO
                )) {

            throw new IllegalArgumentException(
                    "Ya existe un paciente registrado con el teléfono: " + telefono
            );
        }
    }

    private void validarCambiosUnicos(PacienteRequest request, Long id) {

        log.info("Validando email al actualizar...");

        if (pacienteRepository
                .existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                        request.email(),
                        EstadoRegistro.ACTIVO,
                        id
                )) {

            throw new IllegalArgumentException(
                    "Ya existe un paciente registrado con el email: "
                            + request.email()
            );
        }

        log.info("Validando teléfono al actualizar...");

        if (pacienteRepository
                .existsByTelefonoIgnoreCaseAndEstadoRegistroAndIdNot(
                        request.telefono(),
                        EstadoRegistro.ACTIVO,
                        id
                )) {

            throw new IllegalArgumentException(
                    "Ya existe un paciente registrado con el teléfono: "
                            + request.telefono()
            );
        }
    }
}
