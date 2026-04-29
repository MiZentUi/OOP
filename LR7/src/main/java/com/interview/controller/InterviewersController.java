package com.interview.controller;

import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import com.interview.api.InterviewersApi;
import com.interview.model.UserRequest;
import com.interview.model.UserResponse;
import com.interview.service.InterviewerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class InterviewersController implements InterviewersApi {
    private final InterviewerService service;

    @Override
    public ResponseEntity<Void> deleteInterviewer(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<UserResponse> getInterviewer(Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @Override
    public ResponseEntity<List<UserResponse>> getInterviewers() {
        return ResponseEntity.ok(service.getAll());
    }

    @Override
    public ResponseEntity<UserResponse> updateInterviewer(Long id, @Nullable @Valid UserRequest userRequest) {
        return ResponseEntity.ok(service.update(id, userRequest));
    }
}
