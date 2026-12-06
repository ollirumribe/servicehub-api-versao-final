package com.servicehub.servicehub_api.controller;

import com.servicehub.servicehub_api.dto.ReviewRequest;
import com.servicehub.servicehub_api.dto.ReviewResponse;
import com.servicehub.servicehub_api.dto.ReviewUpdateRequest;
import com.servicehub.servicehub_api.service.reviewService;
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

import java.util.List;

@Tag(name = "Avaliações", description = "Avaliações de ordens concluídas")
@RestController
@RequestMapping("/api/v1")
public class reviewController {

    @Autowired
    private reviewService reviewService;

    @Operation(summary = "Avalia uma ordem concluída (somente o CLIENT da ordem)",
            description = "409 se a ordem não está COMPLETED ou já foi avaliada")
    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/service-requests/{id}/reviews")
    public ResponseEntity<ReviewResponse> criar(@PathVariable Long id,
                                                @Valid @RequestBody ReviewRequest dados,
                                                Authentication authentication) {
        ReviewResponse nova = ReviewResponse.from(reviewService.criar(id, dados, authentication.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(nova);
    }

    @Operation(summary = "Avaliações de um serviço (público, paginado)")
    @GetMapping("/services/{id}/reviews")
    public Page<ReviewResponse> listarPorServico(@PathVariable Long id,
                                                 @PageableDefault(size = 20) Pageable pageable) {
        return reviewService.listarPorServico(id, pageable).map(ReviewResponse::from);
    }

    @Operation(summary = "Lista todas as avaliações")
    @GetMapping("/reviews")
    public List<ReviewResponse> listarTodos() {
        return reviewService.listarTodos().stream().map(ReviewResponse::from).toList();
    }

    @Operation(summary = "Busca uma avaliação pelo ID")
    @GetMapping("/reviews/{id}")
    public ReviewResponse buscarPorId(@PathVariable Long id) {
        return ReviewResponse.from(reviewService.buscarPorId(id));
    }

    @Operation(summary = "Edita uma avaliação (autor ou ADMIN)")
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    @PutMapping("/reviews/{id}")
    public ReviewResponse atualizar(@PathVariable Long id,
                                    @Valid @RequestBody ReviewUpdateRequest dados,
                                    Authentication authentication) {
        return ReviewResponse.from(reviewService.atualizar(id, dados, authentication.getName()));
    }

    @Operation(summary = "Remove uma avaliação (somente ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        reviewService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
