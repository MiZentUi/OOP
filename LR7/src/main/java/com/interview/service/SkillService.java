package com.interview.service;

import java.util.List;

import org.apache.commons.collections4.IterableUtils;
import org.springframework.stereotype.Service;

import com.interview.exception.EntityNotFoundException;
import com.interview.mapper.SkillMapper;
import com.interview.model.SkillRequest;
import com.interview.model.SkillResponse;
import com.interview.repository.SkillRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SkillService {
    private final SkillRepository repository;
    private final SkillMapper mapper;

    public SkillResponse get(Long id) {
        return mapper
                .toSkillResponse(repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Skill", id)));
    }

    public List<SkillResponse> getAll() {
        return mapper.toSkillResponseList(IterableUtils.toList(repository.findAll()));
    }

    public SkillResponse create(SkillRequest skillRequest) {
        var skill = mapper.fromSkillRequest(skillRequest);
        return mapper.toSkillResponse(repository.save(skill));
    }

    public SkillResponse update(Long id, SkillRequest skillRequest) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Skill", id);
        }
        var slot = mapper.fromSkillRequest(skillRequest);
        slot.setId(id);
        return mapper.toSkillResponse(repository.save(slot));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Skill", id);
        }
        repository.deleteById(id);
    }
}
