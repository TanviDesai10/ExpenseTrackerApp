package org.example.auth_service.service;

import org.example.auth_service.entities.UserInfo;
import org.example.auth_service.model.UserInfoDto;
import org.example.auth_service.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

@Component
@AllArgsConstructor
@Data
public class UserDetailsServiceImple implements UserDetailsService
{
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        UserInfo user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Could not found user: " + username));

        return new CustomUserDetails(user);
    }

    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;



    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImple.class);

    public boolean checkIfUserAlreadyExist(UserInfoDto userInfoDto) {
        return userRepository.existsByUsername(userInfoDto.getUsername());
    }

    public boolean signupUser(UserInfoDto userInfoDto) {

        if (checkIfUserAlreadyExist(userInfoDto)) {
            return false;
        }

        String userId = UUID.randomUUID().toString();

        UserInfo user = new UserInfo();
        user.setUsername(userInfoDto.getUsername());
        user.setPassword(passwordEncoder.encode(userInfoDto.getPassword()));

        userRepository.save(user);

        return true;

    }



}