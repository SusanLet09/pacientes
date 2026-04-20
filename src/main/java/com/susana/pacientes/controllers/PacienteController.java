package com.susana.pacientes.controllers;

import com.susana.pacientes.dto.PacienteRequest;
import com.susana.pacientes.dto.PacienteResponse;
import com.susana.pacientes.mappers.CommonMapper;
import com.susana.pacientes.services.PacienteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController extends CommonController<PacienteRequest, PacienteResponse, PacienteService> {
    public PacienteController(PacienteService service) {
        super(service);
    }
}
