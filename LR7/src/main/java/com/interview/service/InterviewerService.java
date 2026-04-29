package com.interview.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.interview.entity.User;
import com.interview.entity.User.Role;
import com.interview.exception.AccessDeniedException;
import com.interview.exception.EntityNotFoundException;
import com.interview.mapper.UserMapper;
import com.interview.model.UserRequest;
import com.interview.model.UserResponse;
import com.interview.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InterviewerService {
    private final UserRepository repository;
    private final UserService userService;
    private final UserMapper mapper;

    public UserResponse get(Long id) {
        return mapper.toUserResponse(repository.findByIdAndRole(id, Role.ROLE_INTERVIEWER)
                .orElseThrow(
                        () -> new EntityNotFoundException(String.format("Interviewer not found with id: %d", id))));
    }

    public List<UserResponse> getAll() {
        return mapper.toUserResponseList(repository.findAllByRole(Role.ROLE_INTERVIEWER));
    }

    public UserResponse update(Long id, UserRequest userRequest) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(String.format("User not found with id: %d", id));
        } else if (!userService.getCurrentUser().getId().equals(id)) {
            throw new AccessDeniedException("Interviewer can update only himself");
        }

        var user = User.builder()
                .id(id)
                .username(userRequest.getUsername())
                .password(userRequest.getPassword())
                .role(Role.ROLE_INTERVIEWER)
                .build();

        return mapper.toUserResponse(repository.save(user));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(String.format("User not found with id: %d", id));
        } else if (!userService.getCurrentUser().getId().equals(id)) {
            throw new AccessDeniedException("Interviewer can delete only himself");
        }
        repository.deleteById(id);
    }
}
