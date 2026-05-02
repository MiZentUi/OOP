package com.interview.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.interview.entity.Feedback;
import com.interview.model.FeedbackRequest;
import com.interview.model.FeedbackResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = { SessionMapper.class, SkillMapper.class })
public interface FeedbackMapper {
    FeedbackResponse toFeedbackResponse(Feedback feedback);

    List<FeedbackResponse> toFeedbackResponseList(List<Feedback> feedbacks);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "session", ignore = true)
    @Mapping(target = "skills", ignore = true)
    Feedback fromFeedbackRequest(FeedbackRequest feedbackRequest);
}
