package com.interview.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.interview.entity.Skill;
import com.interview.model.SkillRequest;
import com.interview.model.SkillResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SkillMapper {
    SkillResponse toSkillResponse(Skill slot);

    @Mapping(target = "id", ignore = true)
    Skill fromSkillRequest(SkillRequest skillRequest);

    List<SkillResponse> toSkillResponseList(List<Skill> slots);
}
