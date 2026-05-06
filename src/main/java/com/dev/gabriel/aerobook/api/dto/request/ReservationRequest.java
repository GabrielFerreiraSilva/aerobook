package com.dev.gabriel.aerobook.api.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReservationRequest(
    @NotNull(message = "O ID do voo é obrigatório")
    UUID flightId,

    @NotBlank(message = "O nome do passageiro é obrigatório")
    String passengerName,

    @NotBlank(message = "O documento do passageiro é obrigatório")
    String passengerDocument,

    @NotBlank(message = "O token de pagamento é obrigatório")
    String paymentToken
) {
}
