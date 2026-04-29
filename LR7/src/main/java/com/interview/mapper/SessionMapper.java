package com.interview.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import com.interview.entity.Session;
import com.interview.model.SessionRequest;
import com.interview.model.SessionResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = TaskMapper.class)
public interface SessionMapper {
    @Mapping(target = "candidate", source = "candidate.id")
    @Mapping(target = "slot", source = "slot.id")
    SessionResponse toSessionResponse(Session session);

    List<SessionResponse> toSessionResponseList(List<Session> sessions);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "slot", ignore = true)
    @Mapping(target = "candidate", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    Session fromSessionRequest(SessionRequest sessionRequest);
}
