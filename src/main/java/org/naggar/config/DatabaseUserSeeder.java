package org.naggar.config;

import org.naggar.entity.Role;
import org.naggar.entity.RoleName;
import org.naggar.repository.RoleRepository;
import org.naggar.repository.UserRepository;
import org.naggar.service.UserService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseUserSeeder {

    @Bean
    ApplicationRunner seedDevelopmentUsers(
            RoleRepository roleRepository,
            UserRepository userRepository,
            UserService userService) {
        return arguments -> {
            for (RoleName roleName : RoleName.values()) {
                roleRepository.findByName(roleName).orElseGet(() -> roleRepository.save(new Role(roleName)));
            }

            if (userRepository.findByUsername("employee").isEmpty()) {
                userService.createUser("employee", "Employee@123", RoleName.EMPLOYEE);
            }
            if (userRepository.findByUsername("supervisor").isEmpty()) {
                userService.createUser("supervisor", "Supervisor@123", RoleName.SUPERVISOR);
            }
        };
    }
}
