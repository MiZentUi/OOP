package com.interview.service;

import java.util.List;

import org.apache.commons.collections4.IterableUtils;
import org.springframework.stereotype.Service;

import com.interview.entity.Slot;
import com.interview.exception.AccessDeniedException;
import com.interview.exception.EntityNotFoundException;
import com.interview.mapper.SlotMapper;
import com.interview.model.SlotRequest;
import com.interview.model.SlotResponse;
import com.interview.repository.SlotRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SlotService {
    private final SlotRepository repository;
    private final SlotMapper mapper;
    private final UserService userService;

    public List<SlotResponse> getAll() {
        return mapper.toSlotResponseList(
                IterableUtils.toList(repository.findAllByInterviewer(userService.getCurrentUser())));
    }

    public SlotResponse create(SlotRequest slotRequest) {
        var slot = mapper.fromSlotRequest(slotRequest);
        slot.setInterviewer(userService.getCurrentUser());
        return mapper.toSlotResponse(repository.save(slot));
    }

    public SlotResponse update(Long id, SlotRequest slotRequest) {
        checkAccess(id);

        var slot = Slot.builder()
                .id(id)
                .begin(slotRequest.getBegin())
                .end(slotRequest.getEnd())
                .interviewer(userService.getCurrentUser())
                .build();

        return mapper.toSlotResponse(repository.save(slot));
    }

    public void delete(Long id) {
        checkAccess(id);
        repository.deleteById(id);
    }

    private void checkAccess(Long id) {
        var slot = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Slot", id));
        if (!userService.getCurrentUser().getId().equals(slot.getInterviewer().getId())) {
            throw new AccessDeniedException("This slot is not yours");
        }
    }
}
