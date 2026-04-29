package com.interview.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.UriComponentsBuilder;

import com.interview.api.FeedbackApi;
import com.interview.model.FeedbackRequest;
import com.interview.model.FeedbackResponse;
import com.interview.service.FeedbackService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class FeedbackController implements FeedbackApi {
    private final FeedbackService service;

    @Override
    public ResponseEntity<FeedbackResponse> createFeedback(@Valid FeedbackRequest feedbackRequest) {
        var feedback = service.create(feedbackRequest);
        return ResponseEntity.created(
                UriComponentsBuilder.fromPath("/sessions/{id}")
                        .queryParam("id", feedback.getId())
                        .build().toUri())
                .body(feedback);
    }

    @Override
    public ResponseEntity<Void> deleteFeedback(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        return ResponseEntity.ok(service.getAll());
    }

    @Override
    public ResponseEntity<FeedbackResponse> getFeedback(Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @Override
    public ResponseEntity<FeedbackResponse> updateFeedback(Long id, @Valid FeedbackRequest feedbackRequest) {
        return ResponseEntity.ok(service.update(id, feedbackRequest));
    }
}
