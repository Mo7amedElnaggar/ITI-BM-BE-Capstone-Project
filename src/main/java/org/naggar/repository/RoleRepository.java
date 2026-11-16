package org.naggar.repository;

import java.util.Optional;
import org.naggar.entity.Role;
import org.naggar.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
