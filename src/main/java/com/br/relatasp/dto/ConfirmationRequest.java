package com.br.relatasp.dto;

import jakarta.validation.constraints.NotNull;

public record ConfirmationRequest(@NotNull Boolean stillThere) {
}
