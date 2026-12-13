package com.devconnect.DevConnect.dto.developer;

/** Bounded view of a developer, used as "owner" inside a project response. */
public record DeveloperSummaryDTO(
        Long id,
        String name,
        String email
) {}