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
public class CandidateService {
    private final UserRepository repository;
    private final UserService userService;
    private final UserMapper mapper;

    public UserResponse get(Long id) {
        var user = userService.getCurrentUser();
        if (user.getRole() == Role.ROLE_CANDIDATE) {
            if (user.getId().equals(id)) {
                return mapper.toUserResponse(user);
            } else {
                throw new AccessDeniedException("Candidate can only get himself");
            }
        }
        return mapper.toUserResponse(repository.findByIdAndRole(id, Role.ROLE_CANDIDATE)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Candidate not found with id: %d", id))));
    }

    public List<UserResponse> getAll() {
        return mapper.toUserResponseList(repository.findAllByRole(Role.ROLE_CANDIDATE));
    }

    public UserResponse update(Long id, UserRequest userRequest) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(String.format("User not found with id: %d", id));
        } else if (!userService.getCurrentUser().getId().equals(id)) {
            throw new AccessDeniedException("Candidate can update only himself");
        }

        var user = User.builder()
                .id(id)
                .username(userRequest.getUsername())
                .password(userRequest.getPassword())
                .role(Role.ROLE_CANDIDATE)
                .build();

        return mapper.toUserResponse(repository.save(user));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(String.format("User not found with id: %d", id));
        } else if (!userService.getCurrentUser().getId().equals(id)) {
            throw new AccessDeniedException("Candidate can delete only himself");
        }
        repository.deleteById(id);
    }
}
