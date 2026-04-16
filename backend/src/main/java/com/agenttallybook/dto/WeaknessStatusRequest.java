package com.agenttallybook.dto;

import com.agenttallybook.domain.WeaknessStatus;
import jakarta.validation.constraints.NotNull;

public record WeaknessStatusRequest(@NotNull WeaknessStatus status) {
}
