package com.devconnect.DevConnect.dto.skill;

/** Small, flat view of a Skill — used inside developer and project responses. */
public record SkillSummaryDTO(
        Long id,
        String name,
        String category
) {}