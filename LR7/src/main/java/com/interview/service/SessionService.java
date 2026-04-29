package com.interview.service;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.collections4.IterableUtils;
import org.springframework.stereotype.Service;

import com.interview.entity.Session;
import com.interview.exception.AccessDeniedException;
import com.interview.exception.EntityNotFoundException;
import com.interview.mapper.SessionMapper;
import com.interview.model.SessionRequest;
import com.interview.model.SessionResponse;
import com.interview.repository.SessionRepository;
import com.interview.repository.SlotRepository;
import com.interview.repository.TaskRepository;
import com.interview.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SessionService {
    private final SessionMapper mapper;
    private final SessionRepository repository;
    private final SlotRepository slotRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final UserService userService;

    public List<SessionResponse> getAll() {
        return mapper.toSessionResponseList(IterableUtils.toList(repository.findAll()));
    }

    public SessionResponse get(Long id) {
        return mapper.toSessionResponse(
                repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Session", id)));
    }

    public SessionResponse create(SessionRequest sessionRequest) {
        var user = userService.getCurrentUser();

        var slotId = sessionRequest.getSlot();
        var slot = slotRepository.findById(slotId).orElseThrow(() -> new EntityNotFoundException("Slot", slotId));
        var candidateId = sessionRequest.getCandidate();
        var candidate = userRepository.findById(candidateId)
                .orElseThrow(() -> new EntityNotFoundException("Candidate", candidateId));

        var tasks = sessionRequest.getTasks().stream()
                .map(t -> taskRepository.findById(t).orElseThrow(() -> new EntityNotFoundException("Task", t)))
                .collect(Collectors.toSet());

        if (!slot.getInterviewer().equals(user)) {
            throw new AccessDeniedException("This slot is not yours");
        }

        var session = Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build();

        return mapper.toSessionResponse(repository.save(session));
    }

    public SessionResponse update(Long id, SessionRequest sessionRequest) {
        var user = userService.getCurrentUser();

        checkSession(id);

        var slotId = sessionRequest.getSlot();
        var slot = slotRepository.findById(slotId).orElseThrow(() -> new EntityNotFoundException("Slot", slotId));
        var candidateId = sessionRequest.getCandidate();
        var candidate = userRepository.findById(candidateId)
                .orElseThrow(() -> new EntityNotFoundException("Candidate", candidateId));

        var tasks = sessionRequest.getTasks().stream()
                .map(t -> taskRepository.findById(t).orElseThrow(() -> new EntityNotFoundException("Task", t)))
                .collect(Collectors.toSet());

        if (!slot.getInterviewer().equals(user)) {
            throw new AccessDeniedException("This slot is not yours");
        }

        var session = Session.builder()
                .id(id)
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build();

        return mapper.toSessionResponse(repository.save(session));
    }

    public void delete(Long id) {
        repository.delete(checkSession(id));
    }

    private Session checkSession(Long id) {
        var user = userService.getCurrentUser();

        var session = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Session", id));

        if (!user.equals(session.getSlot().getInterviewer())) {
            throw new AccessDeniedException("Interviewer can update only himself");
        }

        return session;
    }
}
