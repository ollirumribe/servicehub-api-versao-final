package com.servicehub.servicehub_api.controller;

import com.servicehub.servicehub_api.dto.ServiceOfferingRequest;
import com.servicehub.servicehub_api.dto.ServiceOfferingResponse;
import com.servicehub.servicehub_api.service.serviceOfferingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Serviços", description = "Catálogo de serviços publicados pelos prestadores")
@RestController
@RequestMapping("/api/v1/services")
public class ServiceOfferingController {

    @Autowired
    private serviceOfferingService serviceOfferingService;

    @Operation(summary = "Lista os serviços ativos (público, paginado)")
    @GetMapping
    public Page<ServiceOfferingResponse> listar(@PageableDefault(size = 20) Pageable pageable) {
        return serviceOfferingService.listarAtivos(pageable).map(ServiceOfferingResponse::from);
    }

    @Operation(summary = "Busca um serviço pelo ID (público)")
    @GetMapping("/{id}")
    public ServiceOfferingResponse buscarPorId(@PathVariable Long id) {
        return ServiceOfferingResponse.from(serviceOfferingService.buscarPorId(id));
    }

    @Operation(summary = "Publica um serviço (somente PROVIDER)",
            description = "O providerId vem do token, não do corpo. CLIENT recebe 403.")
    @PreAuthorize("hasRole('PROVIDER')")
    @PostMapping
    public ResponseEntity<ServiceOfferingResponse> criar(@Valid @RequestBody ServiceOfferingRequest dados,
                                                         Authentication authentication) {
        ServiceOfferingResponse novo = ServiceOfferingResponse.from(
                serviceOfferingService.criar(dados, authentication.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    @Operation(summary = "Desativa um serviço (dono ou ADMIN) - exclusão lógica")
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id, Authentication authentication) {
        serviceOfferingService.desativar(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
