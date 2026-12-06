package com.servicehub.servicehub_api.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Ordem de serviço: um cliente contrata um serviço de um prestador. */
@Entity
@Table(name = "service_requests")
@Data
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceOffering service;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private usuario client;

    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private usuario provider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.PENDING;

    // Preço copiado do serviço no momento da contratação:
    // se o prestador reajustar o serviço depois, esta ordem não muda.
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    private LocalDateTime scheduledAt;

    @Column(length = 1000)
    private String notes;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
