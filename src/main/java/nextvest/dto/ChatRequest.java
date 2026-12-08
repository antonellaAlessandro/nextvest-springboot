package nextvest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Escribí tu consulta")
        @Size(max = 500, message = "La consulta puede tener hasta 500 caracteres")
        String message
) {}
