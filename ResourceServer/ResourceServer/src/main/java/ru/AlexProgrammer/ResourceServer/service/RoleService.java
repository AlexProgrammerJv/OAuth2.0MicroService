package ru.AlexProgrammer.ResourceServer.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.AlexProgrammer.ResourceServer.entity.Role;
import ru.AlexProgrammer.ResourceServer.repository.RoleRepository;


import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    public Set<Role> purposeOfRole(Set<String> rolesFromBody) {
        log.info("Проверка наличие ролей");
        Role userRole = new Role();
        Set<Role> roles = new HashSet<>();
        if (rolesFromBody == null) {
            log.info("Роль не установлена");
            userRole = roleRepository.findByRoleName(Role.ERole.ROLE_USER)
                    .orElseGet(() -> {
                        Role newRole = new Role();
                        newRole.setRoleName(Role.ERole.ROLE_USER);
                        return roleRepository.save(newRole);
                    });
            roles.add(userRole);
            log.info("Назначение роли по умолчанию -> USER");
        }
        return roles;
    }
}
