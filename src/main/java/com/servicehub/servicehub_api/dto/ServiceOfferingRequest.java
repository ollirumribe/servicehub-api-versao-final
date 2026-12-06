package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.ServiceCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/** Dados para publicar um serviço. Não tem providerId: quem publica é quem está no token. */
@Data
@Schema(description = "Dados para publicar um serviço no catálogo")
public class ServiceOfferingRequest {

    @NotBlank(message = "O título é obrigatório")
    @Size(min = 3, max = 100, message = "O título deve ter entre 3 e 100 caracteres")
    @Schema(example = "Instalação elétrica residencial")
    private String title;

    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
    @Schema(example = "Tomadas, disjuntores e fiação")
    private String description;

    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
    @Schema(example = "150.00")
    private BigDecimal price;

    @NotNull(message = "A categoria é obrigatória")
    @Schema(example = "ELETRICA")
    private ServiceCategory category;
}
