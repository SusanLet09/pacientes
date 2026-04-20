package com.susana.pacientes.mappers;

import com.susana.pacientes.dto.PacienteRequest;
import com.susana.pacientes.dto.PacienteResponse;
import com.susana.pacientes.entities.Paciente;
import jdk.jfr.Category;
import org.springframework.stereotype.Component;

import java.util.List;

@Component

public class PacienteMapper implements CommonMapper<PacienteRequest, PacienteResponse, Paciente>{


    @Override
    public Paciente requestAEntidad(PacienteRequest request) {

        if (request == null) return  null;

        return Paciente.builder()
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .edad(request.edad())
                .peso(request.peso())
                .estatura(request.estatura())
                .email(request.email())
                .telefono(request.telefono())
                .direccion(request.direccion())
                .build();


    }

    @Override
    public PacienteResponse entidadAResponse(Paciente entidad) {

        if (entidad == null) return null;


        return  new PacienteResponse(
                entidad.getId(),
                String.join("",
                        entidad.getNombre(),
                        entidad.getApellidoPaterno(),
                        entidad.getApellidoMaterno()
                ),
                entidad.getEdad(),
                entidad.getPeso(),
                entidad.getEstatura(),
                entidad.getImc(),
                entidad.getEmail(),
                entidad.getTelefono(),
                entidad.getDireccion(),
                entidad.getNumExpediente()
        );

    }
}

