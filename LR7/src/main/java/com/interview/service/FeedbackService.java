package com.interview.service;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.collections4.IterableUtils;
import org.springframework.stereotype.Service;

import com.interview.entity.Feedback;
import com.interview.exception.AccessDeniedException;
import com.interview.exception.EntityNotFoundException;
import com.interview.mapper.FeedbackMapper;
import com.interview.model.FeedbackRequest;
import com.interview.model.FeedbackResponse;
import com.interview.repository.FeedbackRepository;
import com.interview.repository.SessionRepository;
import com.interview.repository.SkillRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    private final UserService userService;
    private final FeedbackMapper mapper;
    private final FeedbackRepository repository;
    private final SessionRepository sessionRepository;
    private final SkillRepository skillRepository;

    public List<FeedbackResponse> getAll() {
        return mapper.toFeedbackResponseList(IterableUtils.toList(repository.findAll()));
    }

    public FeedbackResponse get(Long id) {
        return mapper.toFeedbackResponse(
                repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Feedback", id)));
    }

    public FeedbackResponse create(FeedbackRequest feedbackRequest) {
        var user = userService.getCurrentUser();

        var sessionId = feedbackRequest.getSession();
        var session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Session", sessionId));

        var skills = feedbackRequest.getSkills().stream()
                .map(s -> skillRepository.findById(s).orElseThrow(() -> new EntityNotFoundException("Skill", s)))
                .collect(Collectors.toSet());

        if (!session.getSlot().getInterviewer().equals(user)) {
            throw new AccessDeniedException("This session is not yours");
        }

        var feedback = mapper.fromFeedbackRequest(feedbackRequest);

        feedback.setSession(session);
        feedback.setSkills(skills);

        return mapper.toFeedbackResponse(repository.save(feedback));
    }

    public FeedbackResponse update(Long id, FeedbackRequest feedbackRequest) {
        var user = userService.getCurrentUser();

        checkFeedback(id);

        var sessionId = feedbackRequest.getSession();
        var session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Session", sessionId));

        var skills = feedbackRequest.getSkills().stream()
                .map(s -> skillRepository.findById(s).orElseThrow(() -> new EntityNotFoundException("Skill", s)))
                .collect(Collectors.toSet());

        if (!session.getSlot().getInterviewer().equals(user)) {
            throw new AccessDeniedException("This session is not yours");
        }

        var feedback = mapper.fromFeedbackRequest(feedbackRequest);

        feedback.setId(id);
        feedback.setSession(session);
        feedback.setSkills(skills);

        return mapper.toFeedbackResponse(repository.save(feedback));
    }

    public void delete(Long id) {
        repository.delete(checkFeedback(id));
    }

    private Feedback checkFeedback(Long id) {
        var user = userService.getCurrentUser();

        var feedback = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Feedback", id));

        if (!user.equals(feedback.getSession().getSlot().getInterviewer())) {
            throw new AccessDeniedException("Interviewer can update only himself");
        }

        return feedback;
    }
}
