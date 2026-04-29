package com.interview.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.interview.entity.Feedback;

@Repository
public interface FeedbackRepository extends CrudRepository<Feedback, Long> {
}
