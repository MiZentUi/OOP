package com.interview.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.UriComponentsBuilder;

import com.interview.api.SessionsApi;
import com.interview.model.SessionRequest;
import com.interview.model.SessionResponse;
import com.interview.service.SessionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class SessionsController implements SessionsApi {
    private final SessionService service;

    @Override
    public ResponseEntity<SessionResponse> createSession(@Valid SessionRequest sessionRequest) {
        var session = service.create(sessionRequest);
        return ResponseEntity.created(
                UriComponentsBuilder.fromPath("/sessions/{id}")
                        .queryParam("id", session.getId())
                        .build().toUri())
                .body(session);
    }

    @Override
    public ResponseEntity<Void> deleteSession(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<SessionResponse> getSession(Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @Override
    public ResponseEntity<List<SessionResponse>> getSessions() {
        return ResponseEntity.ok(service.getAll());
    }

    @Override
    public ResponseEntity<SessionResponse> updateSession(Long id, @Valid SessionRequest sessionRequest) {
        return ResponseEntity.ok(service.update(id, sessionRequest));
    }
}
