package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.RequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Novo status da ordem")
public class ServiceRequestStatusRequest {

    @NotNull(message = "O status é obrigatório")
    @Schema(example = "ACCEPTED")
    private RequestStatus status;
}
