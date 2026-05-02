package com.interview.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import com.interview.entity.Session;
import com.interview.model.SessionResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = { UserMapper.class, SlotMapper.class,
        TaskMapper.class })
public interface SessionMapper {
    SessionResponse toSessionResponse(Session session);

    List<SessionResponse> toSessionResponseList(List<Session> sessions);
}
