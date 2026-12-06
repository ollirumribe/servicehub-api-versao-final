package com.servicehub.servicehub_api.controller;

import com.servicehub.servicehub_api.dto.ServiceRequestCreateRequest;
import com.servicehub.servicehub_api.dto.ServiceRequestResponse;
import com.servicehub.servicehub_api.dto.ServiceRequestStatusRequest;
import com.servicehub.servicehub_api.service.serviceRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Ordens de serviço", description = "Contratação e acompanhamento de serviços")
@RestController
@RequestMapping("/api/v1/service-requests")
public class ServiceRequestController {

    @Autowired
    private serviceRequestService serviceRequestService;

    @Operation(summary = "Lista as ordens do usuário logado (ADMIN vê todas)")
    @GetMapping
    public List<ServiceRequestResponse> listar(Authentication authentication) {
        return serviceRequestService.listarVisiveis(authentication.getName())
                .stream().map(ServiceRequestResponse::from).toList();
    }

    @Operation(summary = "Busca uma ordem (só cliente, prestador da ordem ou ADMIN)")
    @GetMapping("/{id}")
    public ServiceRequestResponse buscarPorId(@PathVariable Long id, Authentication authentication) {
        return ServiceRequestResponse.from(serviceRequestService.buscarPorId(id, authentication.getName()));
    }

    @Operation(summary = "Contrata um serviço (somente CLIENT)",
            description = "A ordem nasce PENDING e o totalPrice é copiado do preço do serviço")
    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping
    public ResponseEntity<ServiceRequestResponse> criar(@Valid @RequestBody ServiceRequestCreateRequest dados,
                                                        Authentication authentication) {
        ServiceRequestResponse nova = ServiceRequestResponse.from(
                serviceRequestService.criar(dados, authentication.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(nova);
    }

    @Operation(summary = "Muda o status da ordem",
            description = "PENDING→ACCEPTED→IN_PROGRESS→COMPLETED, ou CANCELLED. Transição proibida: 409")
    @PatchMapping("/{id}/status")
    public ServiceRequestResponse atualizarStatus(@PathVariable Long id,
                                                  @Valid @RequestBody ServiceRequestStatusRequest dados,
                                                  Authentication authentication) {
        return ServiceRequestResponse.from(
                serviceRequestService.atualizarStatus(id, dados.getStatus(), authentication.getName()));
    }

    @Operation(summary = "Remove uma ordem (somente ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        serviceRequestService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
