package io.github.snwlee.accessbroker.access;

import jakarta.validation.constraints.NotBlank;

public record AccessRequest(
        @NotBlank String user,
        @NotBlank String namespace,
        @NotBlank String role,
        Long ttlSeconds) {}
