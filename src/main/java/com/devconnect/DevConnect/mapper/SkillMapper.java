package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public final class SkillMapper {

    private SkillMapper() {}

    public static SkillSummaryDTO toSummary(Skill skill) {
        return new SkillSummaryDTO(skill.getSkillId(), skill.getName(), skill.getCategory());
    }

    public static List<SkillSummaryDTO> toSummaryList(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream().map(SkillMapper::toSummary).toList();
    }
}
