package com.gcu.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long>
{
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByRoleAndEnabled(String role, boolean enabled);

    long countByRoleAndEnabled(String role, boolean enabled);
}
