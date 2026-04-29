package com.interview.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.UriComponentsBuilder;

import com.interview.api.TasksApi;
import com.interview.model.TaskRequest;
import com.interview.model.TaskResponse;
import com.interview.service.TaskService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class TasksController implements TasksApi {
    private final TaskService service;

    @Override
    public ResponseEntity<TaskResponse> createTask(@Valid TaskRequest taskRequest) {
        var taskResponse = service.create(taskRequest);
        return ResponseEntity.created(
                UriComponentsBuilder.fromPath("/slots/{id}")
                        .queryParam("id", taskResponse.getId())
                        .build().toUri())
                .body(taskResponse);

    }

    @Override
    public ResponseEntity<Void> deleteTask(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<TaskResponse>> getTasks() {
        return ResponseEntity.ok(service.getAll());
    }

    @Override
    public ResponseEntity<TaskResponse> updateTask(Long id, @Valid TaskRequest taskRequest) {
        return ResponseEntity.ok(service.update(id, taskRequest));
    }

}
