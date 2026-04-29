package com.interview.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.interview.entity.Skill;

@Repository
public interface SkillRepository extends CrudRepository<Skill, Long> {
}
