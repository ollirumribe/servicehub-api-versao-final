package com.servicehub.servicehub_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/** Dados para contratar um serviço. O preço não vem aqui: é copiado do serviço. */
@Data
@Schema(description = "Dados para contratar um serviço")
public class ServiceRequestCreateRequest {

    @NotNull(message = "O serviço é obrigatório")
    @Schema(example = "1")
    private Long serviceId;

    @NotNull(message = "A data agendada é obrigatória")
    @Future(message = "A data agendada deve estar no futuro")
    @Schema(example = "2027-01-15T09:00:00")
    private LocalDateTime scheduledAt;

    @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres")
    @Schema(example = "Apartamento 302")
    private String notes;
}
