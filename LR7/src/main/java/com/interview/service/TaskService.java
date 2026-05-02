package com.interview.service;

import java.util.List;

import org.apache.commons.collections4.IterableUtils;
import org.springframework.stereotype.Service;

import com.interview.entity.Subject;
import com.interview.exception.EntityNotFoundException;
import com.interview.mapper.TaskMapper;
import com.interview.model.TaskRequest;
import com.interview.model.TaskResponse;
import com.interview.repository.SubjectRepository;
import com.interview.repository.TaskRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class TaskService {
    private final TaskMapper mapper;
    private final TaskRepository repository;
    private final SubjectRepository subjectRepository;

    public List<TaskResponse> getAll() {
        return mapper.toTaskResponseList(IterableUtils.toList(repository.findAll()));
    }

    public TaskResponse create(TaskRequest taskRequest) {
        var task = mapper.fromTaskRequest(taskRequest);
        var subject = subjectRepository.findByName(taskRequest.getSubject())
                .orElseGet(() -> subjectRepository.save(
                        Subject.builder()
                                .name(taskRequest.getSubject())
                                .build()));
        task.setSubject(subject);
        subjectRepository.save(task.getSubject());
        return mapper.toTaskResponse(repository.save(task));
    }

    public TaskResponse update(Long id, TaskRequest taskRequest) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Task", id);
        }
        var task = mapper.fromTaskRequest(taskRequest);
        var subject = subjectRepository.findByName(taskRequest.getSubject())
                .orElseGet(() -> subjectRepository.save(
                        Subject.builder()
                                .name(taskRequest.getSubject())
                                .build()));
        task.setId(id);
        task.setSubject(subject);
        return mapper.toTaskResponse(repository.save(task));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Task", id);
        }
        repository.deleteById(id);
    }
}
