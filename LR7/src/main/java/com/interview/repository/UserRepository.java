package com.interview.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.interview.entity.User;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByUsername(String username);

    Optional<User> findByIdAndRole(Long id, User.Role role);

    boolean existsByUsername(String username);

    List<User> findAllByRole(User.Role role);
}
