package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;

import java.time.LocalDateTime;

public record ProjectMemberSummaryDTO(
        Long developerId,
        String name,
        MemberRole role,
        LocalDateTime joinedAt
) {}
