package com.servicehub.servicehub_api.service;

import com.servicehub.servicehub_api.dto.ReviewRequest;
import com.servicehub.servicehub_api.dto.ReviewUpdateRequest;
import com.servicehub.servicehub_api.exception.BusinessException;
import com.servicehub.servicehub_api.exception.ResourceNotFoundException;
import com.servicehub.servicehub_api.model.RequestStatus;
import com.servicehub.servicehub_api.model.Review;
import com.servicehub.servicehub_api.model.Role;
import com.servicehub.servicehub_api.model.ServiceRequest;
import com.servicehub.servicehub_api.model.usuario;
import com.servicehub.servicehub_api.repository.reviewRepository;
import com.servicehub.servicehub_api.Util.Sanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class reviewService {

    @Autowired
    private reviewRepository reviewRepository;

    @Autowired
    private serviceRequestService serviceRequestService;

    @Autowired
    private serviceOfferingService serviceOfferingService;

    @Autowired
    private usuarioService usuarioService;

    public List<Review> listarTodos() {
        return reviewRepository.findAll();
    }

    public Review buscarPorId(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avaliação não encontrada"));
    }

    // Avaliações de um serviço do catálogo (rota pública)
    public Page<Review> listarPorServico(Long serviceId, Pageable pageable) {
        serviceOfferingService.buscarPorId(serviceId); // 404 se o serviço não existe
        return reviewRepository.findByServiceRequestServiceId(serviceId, pageable);
    }

    public Review criar(Long serviceRequestId, ReviewRequest dados, String emailLogado) {
        ServiceRequest ordem = serviceRequestService.buscarPorId(serviceRequestId);
        usuario logado = usuarioService.buscarPorEmail(emailLogado);

        if (!ordem.getClient().getId().equals(logado.getId())) {
            throw new AccessDeniedException("Só o cliente da ordem pode avaliá-la");
        }
        if (ordem.getStatus() != RequestStatus.COMPLETED) {
            throw new BusinessException("Só é possível avaliar ordens concluídas");
        }
        if (reviewRepository.existsByServiceRequestId(ordem.getId())) {
            throw new BusinessException("Esta ordem já foi avaliada");
        }

        Review review = new Review();
        review.setRating(dados.getRating());
        review.setComment(Sanitizer.limpar(dados.getComment()));
        review.setServiceRequest(ordem);
        return reviewRepository.save(review);
    }

    public Review atualizar(Long id, ReviewUpdateRequest dados, String emailLogado) {
        Review review = buscarPorId(id);
        usuario logado = usuarioService.buscarPorEmail(emailLogado);
        boolean ehAutor = review.getServiceRequest().getClient().getId().equals(logado.getId());
        if (logado.getRole() != Role.ADMIN && !ehAutor) {
            throw new AccessDeniedException("Acesso negado");
        }
        review.setRating(dados.getRating());
        review.setComment(Sanitizer.limpar(dados.getComment()));
        return reviewRepository.save(review);
    }

    public void deletar(Long id) {
        buscarPorId(id);
        reviewRepository.deleteById(id);
    }
}
