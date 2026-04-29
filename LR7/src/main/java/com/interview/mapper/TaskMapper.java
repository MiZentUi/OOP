package com.interview.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.interview.entity.Task;
import com.interview.model.TaskRequest;
import com.interview.model.TaskResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TaskMapper {
    @Mapping(target = "subject", source = "subject.name")
    TaskResponse toTaskResponse(Task task);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sessions", ignore = true)
    @Mapping(target = "subject", ignore = true)
    Task fromTaskRequest(TaskRequest taskRequest);

    List<TaskResponse> toTaskResponseList(List<Task> tasks);
}
