package com.servicehub.servicehub_api.service;

import com.servicehub.servicehub_api.dto.ServiceRequestCreateRequest;
import com.servicehub.servicehub_api.exception.BusinessException;
import com.servicehub.servicehub_api.exception.InvalidTransitionException;
import com.servicehub.servicehub_api.exception.ResourceNotFoundException;
import com.servicehub.servicehub_api.model.RequestStatus;
import com.servicehub.servicehub_api.model.Role;
import com.servicehub.servicehub_api.model.ServiceOffering;
import com.servicehub.servicehub_api.model.ServiceRequest;
import com.servicehub.servicehub_api.model.usuario;
import com.servicehub.servicehub_api.repository.reviewRepository;
import com.servicehub.servicehub_api.repository.serviceRepository;
import com.servicehub.servicehub_api.Util.Sanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class serviceRequestService {

    @Autowired
    private serviceRepository serviceRepository;

    @Autowired
    private reviewRepository reviewRepository;

    @Autowired
    private usuarioService usuarioService;

    @Autowired
    private serviceOfferingService serviceOfferingService;

    // Cada um vê só as próprias ordens; ADMIN vê todas
    public List<ServiceRequest> listarVisiveis(String emailLogado) {
        usuario logado = usuarioService.buscarPorEmail(emailLogado);
        return switch (logado.getRole()) {
            case CLIENT -> serviceRepository.findByClientId(logado.getId());
            case PROVIDER -> serviceRepository.findByProviderId(logado.getId());
            case ADMIN -> serviceRepository.findAll();
        };
    }

    public ServiceRequest buscarPorId(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de serviço não encontrada"));
    }

    public ServiceRequest buscarPorId(Long id, String emailLogado) {
        ServiceRequest ordem = buscarPorId(id);
        verificarParticipante(ordem, usuarioService.buscarPorEmail(emailLogado));
        return ordem;
    }

    // Cliente contrata: a ordem nasce PENDING e copia o preço do serviço
    public ServiceRequest criar(ServiceRequestCreateRequest dados, String emailLogado) {
        usuario cliente = usuarioService.buscarPorEmail(emailLogado);
        if (cliente.getRole() != Role.CLIENT) {
            throw new AccessDeniedException("Só clientes contratam serviços");
        }
        ServiceOffering servico = serviceOfferingService.buscarPorId(dados.getServiceId());
        if (!servico.isActive()) {
            throw new BusinessException("Este serviço não está mais disponível");
        }

        ServiceRequest nova = new ServiceRequest();
        nova.setService(servico);
        nova.setClient(cliente);
        nova.setProvider(servico.getProvider());
        nova.setStatus(RequestStatus.PENDING);
        nova.setTotalPrice(servico.getPrice());
        nova.setScheduledAt(dados.getScheduledAt());
        nova.setNotes(Sanitizer.limpar(dados.getNotes()));
        return serviceRepository.save(nova);
    }

    /**
     * Muda o status seguindo a máquina de estados (RequestStatus).
     * - aceitar, iniciar e concluir: só o prestador da ordem
     * - cancelar: cliente ou prestador da ordem
     * - transição proibida (ex.: COMPLETED -> PENDING): 409
     */
    public ServiceRequest atualizarStatus(Long id, RequestStatus novoStatus, String emailLogado) {
        ServiceRequest ordem = buscarPorId(id);
        usuario logado = usuarioService.buscarPorEmail(emailLogado);
        verificarParticipante(ordem, logado);

        boolean ehPrestador = ordem.getProvider().getId().equals(logado.getId());
        boolean ehAdmin = logado.getRole() == Role.ADMIN;
        if (novoStatus != RequestStatus.CANCELLED && !ehPrestador && !ehAdmin) {
            throw new AccessDeniedException("Só o prestador da ordem pode mudar para " + novoStatus);
        }

        if (!ordem.getStatus().podeIrPara(novoStatus)) {
            throw new InvalidTransitionException(
                    "Não é possível mudar de " + ordem.getStatus() + " para " + novoStatus);
        }

        ordem.setStatus(novoStatus);
        ordem.setUpdatedAt(LocalDateTime.now());
        return serviceRepository.save(ordem);
    }

    public void deletar(Long id) {
        buscarPorId(id);
        reviewRepository.findByServiceRequestId(id).ifPresent(reviewRepository::delete);
        serviceRepository.deleteById(id);
    }

    // Proteção contra BOLA: só o cliente, o prestador da ordem ou um ADMIN
    private void verificarParticipante(ServiceRequest ordem, usuario logado) {
        boolean ehAdmin = logado.getRole() == Role.ADMIN;
        boolean ehCliente = ordem.getClient().getId().equals(logado.getId());
        boolean ehPrestador = ordem.getProvider().getId().equals(logado.getId());
        if (!ehAdmin && !ehCliente && !ehPrestador) {
            throw new AccessDeniedException("Esta ordem pertence a outras pessoas");
        }
    }
}
