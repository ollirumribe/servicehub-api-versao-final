package com.servicehub.servicehub_api.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Data
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer rating;
    private String comment;

    // Uma avaliação por ordem de serviço
    @OneToOne
    @JoinColumn(name = "service_request_id", unique = true)
    private ServiceRequest serviceRequest;

    private LocalDateTime createdAt = LocalDateTime.now();
}
