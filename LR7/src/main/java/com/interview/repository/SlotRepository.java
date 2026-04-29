package com.interview.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.interview.entity.Slot;
import com.interview.entity.User;

@Repository
public interface SlotRepository extends CrudRepository<Slot, Long> {
    List<Slot> findAllByInterviewer(User interviewer);

    Optional<Slot> findByIdAndInterviewer(Long id, User interviewer);
}
