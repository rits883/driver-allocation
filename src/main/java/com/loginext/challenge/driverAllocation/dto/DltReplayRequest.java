package com.loginext.challenge.driverAllocation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record DltReplayRequest(
        @NotNull
        @PositiveOrZero
        Integer partition,

        @NotNull
        @PositiveOrZero
        Long offset) {
}
