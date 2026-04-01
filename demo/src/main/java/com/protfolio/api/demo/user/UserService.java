package com.protfolio.api.demo.user;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService implements UserDetailsService {
    
    private final UserRepository repository;

    private final PasswordEncoder encoder;

    public UserService(UserRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = repository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPasswordHash())
            .authorities("USER")
            .build();
    }

    public UserResponse authenticateUser(LoginUserRequest request) {
        
        User user = repository.findByEmail(request.email())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not existed."));
        
        if (encoder.matches(request.password(), user.getPasswordHash())) {
            return UserResponse.from(user);
        } else {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Password is not matched.");
        }
    }

    public UserResponse registerUser(RegisterUserRequest request) {
        
        if (repository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already existed.");
        }

        User user = new User(request.email(), encoder.encode(request.password()));
        return UserResponse.from(repository.save(user));
    }
}
