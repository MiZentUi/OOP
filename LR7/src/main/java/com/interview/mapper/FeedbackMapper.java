package com.interview.mapper;

import java.util.List;
import java.util.Set;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

import com.interview.entity.Feedback;
import com.interview.entity.Skill;
import com.interview.model.FeedbackRequest;
import com.interview.model.FeedbackResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = SessionMapper.class)
public interface FeedbackMapper {
    @Mapping(target = "skills", source = "skills", qualifiedByName = "toSkillIds")
    FeedbackResponse toFeedbackResponse(Feedback feedback);

    List<FeedbackResponse> toFeedbackResponseList(List<Feedback> feedbacks);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "session", ignore = true)
    @Mapping(target = "skills", ignore = true)
    Feedback fromFeedbackRequest(FeedbackRequest feedbackRequest);

    @Named("toSkillIds")
    default List<Long> toSkillIds(Set<Skill> tasks) {
        return tasks != null ? tasks.stream().map(Skill::getId).toList() : null;
    }
}
