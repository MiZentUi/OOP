package com.interview.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.UriComponentsBuilder;

import com.interview.api.SkillsApi;
import com.interview.model.SkillRequest;
import com.interview.model.SkillResponse;
import com.interview.service.SkillService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class SkillsController implements SkillsApi {
    private final SkillService service;

    @Override
    public ResponseEntity<SkillResponse> createSkill(@Valid SkillRequest skillRequest) {
        var skillResponse = service.create(skillRequest);
        return ResponseEntity.created(
                UriComponentsBuilder.fromPath("/slots/{id}")
                        .queryParam("id", skillResponse.getId())
                        .build()
                        .toUri())
                .body(skillResponse);
    }

    @Override
    public ResponseEntity<Void> deleteSkill(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<SkillResponse> getSkill(Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @Override
    public ResponseEntity<List<SkillResponse>> getSkills() {
        return ResponseEntity.ok(service.getAll());
    }
}
