package com.interview.controller;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import com.interview.api.CandidatesApi;
import com.interview.model.UserRequest;
import com.interview.model.UserResponse;
import com.interview.service.CandidateService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@Validated
public class CandidatesController implements CandidatesApi {
    private final CandidateService service;

    @Override
    public ResponseEntity<Void> deleteCandidate(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<UserResponse> getCandidate(Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @Override
    public ResponseEntity<List<UserResponse>> getCandidates() {
        return ResponseEntity.ok(service.getAll());
    }

    @Override
    public ResponseEntity<UserResponse> updateCandidate(Long id, @Valid @Nullable UserRequest userRequest) {
        return ResponseEntity.ok(service.update(id, userRequest));
    }
}
