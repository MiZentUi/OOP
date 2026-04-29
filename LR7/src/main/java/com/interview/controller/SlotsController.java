package com.interview.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.UriComponentsBuilder;

import com.interview.api.SlotsApi;
import com.interview.model.SlotRequest;
import com.interview.model.SlotResponse;
import com.interview.service.SlotService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class SlotsController implements SlotsApi {
    private final SlotService service;

    @Override
    public ResponseEntity<SlotResponse> createSlot(@Valid SlotRequest slotRequest) {
        var slotResponse = service.create(slotRequest);
        return ResponseEntity.created(
                UriComponentsBuilder.fromPath("/slots/{id}")
                        .queryParam("id", slotResponse.getId())
                        .build()
                        .toUri())
                .body(slotResponse);
    }

    @Override
    public ResponseEntity<Void> deleteSlot(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<SlotResponse>> getSlots() {
        return ResponseEntity.ok(service.getAll());
    }

    @Override
    public ResponseEntity<SlotResponse> updateSlot(Long id, @Valid SlotRequest slotRequest) {
        return ResponseEntity.ok(service.update(id, slotRequest));
    }

}
