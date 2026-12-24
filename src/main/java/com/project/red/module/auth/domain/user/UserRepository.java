package com.project.red.module.auth.domain.user;

import org.springframework.data.repository.Repository;

public interface UserRepository extends Repository<User, UserId> {
  User save(User user);

  boolean existsByEmail(String email);
}
