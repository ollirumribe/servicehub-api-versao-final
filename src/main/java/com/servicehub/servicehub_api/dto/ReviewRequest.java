package com.servicehub.servicehub_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Avaliação de uma ordem concluída. A ordem vem na URL: /service-requests/{id}/reviews */
@Data
@Schema(description = "Avaliação de uma ordem de serviço concluída")
public class ReviewRequest {

    @NotNull(message = "A nota é obrigatória")
    @Min(value = 1, message = "A nota mínima é 1")
    @Max(value = 5, message = "A nota máxima é 5")
    @Schema(example = "5")
    private Integer rating;

    @Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres")
    @Schema(example = "Pontual e caprichoso.")
    private String comment;
}
