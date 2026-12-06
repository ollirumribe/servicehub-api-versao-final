package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.ServiceCategory;
import com.servicehub.servicehub_api.model.ServiceOffering;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ServiceOfferingResponse {

    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private ServiceCategory category;
    private Long providerId;
    private String providerName;
    private boolean active;
    private LocalDateTime createdAt;

    public static ServiceOfferingResponse from(ServiceOffering s) {
        ServiceOfferingResponse r = new ServiceOfferingResponse();
        r.setId(s.getId());
        r.setTitle(s.getTitle());
        r.setDescription(s.getDescription());
        r.setPrice(s.getPrice());
        r.setCategory(s.getCategory());
        r.setProviderId(s.getProvider().getId());
        r.setProviderName(s.getProvider().getFullName());
        r.setActive(s.isActive());
        r.setCreatedAt(s.getCreatedAt());
        return r;
    }
}
