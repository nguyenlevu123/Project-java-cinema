package com.re.bookmanagement.service.impl;

import com.re.bookmanagement.model.dto.LoginForm;
import com.re.bookmanagement.model.dto.RegisterForm;
import com.re.bookmanagement.model.entity.Role;
import com.re.bookmanagement.model.entity.User;
import com.re.bookmanagement.model.entity.UserStatus;
import com.re.bookmanagement.repository.UserRepository;
import com.re.bookmanagement.service.AuthService;
import com.re.bookmanagement.service.exception.EmailAlreadyExistsException;
import com.re.bookmanagement.service.exception.InvalidCredentialsException;
import com.re.bookmanagement.service.exception.UserLockedException;
import com.re.bookmanagement.web.SessionUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void register(RegisterForm form) {
        String email = normalizeEmail(form.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User();
        user.setEmail(email);
        user.setFullName(form.getFullName().trim());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.CUSTOMER); 
        user.setStatus(UserStatus.ACTIVE);

        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionUser login(LoginForm form) {
        String email = normalizeEmail(form.getEmail());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> {
                    log.warn("Login failed: email not found: {}", email);
                    return new InvalidCredentialsException();
                });

        if (user.getStatus() == UserStatus.LOCKED) {
            log.warn("Login blocked: user locked. email={}, userId={}", user.getEmail(), user.getId());
            throw new UserLockedException();
        }

        if (!passwordEncoder.matches(form.getPassword(), user.getPasswordHash())) {
            log.warn("Login failed: password mismatch. email={}, userId={}", user.getEmail(), user.getId());
            throw new InvalidCredentialsException();
        }

        log.info("Login success: email={}, userId={}, role={}", user.getEmail(), user.getId(), user.getRole());
        return new SessionUser(user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
