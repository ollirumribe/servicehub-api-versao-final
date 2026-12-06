package com.servicehub.servicehub_api.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Serviço publicado por um prestador no catálogo (tabela "services"). */
@Entity
@Table(name = "services")
@Data
public class ServiceOffering {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceCategory category;

    // Quem publicou: vem sempre do token, nunca do corpo da requisição
    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private usuario provider;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    private LocalDateTime createdAt = LocalDateTime.now();
}
