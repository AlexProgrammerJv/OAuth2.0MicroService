package ru.AlexProgrammer.ResourceServer.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.AlexProgrammer.ResourceServer.security.UserPrincipal;
import ru.AlexProgrammer.ResourceServer.entity.User;
import ru.AlexProgrammer.ResourceServer.repository.UserRepository;


@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameWithRoles(userName)
                .orElseThrow(() -> new UsernameNotFoundException("User не найден"));
        return UserPrincipal.create(user);
    }

    public UserDetails loadUserById(Long id) {
        User user = userRepository.findByUserIdWithRoles(id)
                .orElseThrow(() -> new UsernameNotFoundException("User не найден с id: " + id));
        return UserPrincipal.create(user);
    }
}
