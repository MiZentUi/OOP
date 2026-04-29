package com.interview.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.interview.entity.Task;

@Repository
public interface TaskRepository extends CrudRepository<Task, Long> {
}
