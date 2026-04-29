package com.interview.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.interview.entity.Session;

@Repository
public interface SessionRepository extends CrudRepository<Session, Long> {
}
