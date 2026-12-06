package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.RequestStatus;
import com.servicehub.servicehub_api.model.ServiceRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Ordem de serviço (sem dados sensíveis dos usuários)")
public class ServiceRequestResponse {

    private Long id;
    private Long serviceId;
    private String serviceTitle;
    private Long clientId;
    private String clientName;
    private Long providerId;
    private String providerName;
    private RequestStatus status;
    private BigDecimal totalPrice;
    private LocalDateTime scheduledAt;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ServiceRequestResponse from(ServiceRequest s) {
        ServiceRequestResponse r = new ServiceRequestResponse();
        r.setId(s.getId());
        r.setServiceId(s.getService().getId());
        r.setServiceTitle(s.getService().getTitle());
        r.setClientId(s.getClient().getId());
        r.setClientName(s.getClient().getFullName());
        r.setProviderId(s.getProvider().getId());
        r.setProviderName(s.getProvider().getFullName());
        r.setStatus(s.getStatus());
        r.setTotalPrice(s.getTotalPrice());
        r.setScheduledAt(s.getScheduledAt());
        r.setNotes(s.getNotes());
        r.setCreatedAt(s.getCreatedAt());
        r.setUpdatedAt(s.getUpdatedAt());
        return r;
    }
}
