package com.re.bookmanagement.service.impl;

import com.re.bookmanagement.model.dto.ProfileUpdateForm;
import com.re.bookmanagement.model.dto.UserForm;
import com.re.bookmanagement.model.dto.UserStatsDTO;
import com.re.bookmanagement.model.entity.Role;
import com.re.bookmanagement.model.entity.User;
import com.re.bookmanagement.model.entity.UserStatus;
import com.re.bookmanagement.repository.BookingRepository;
import com.re.bookmanagement.repository.UserRepository;
import com.re.bookmanagement.service.UserService;
import com.re.bookmanagement.service.exception.EmailAlreadyExistsException;
import com.re.bookmanagement.service.exception.UserDeleteConflictException;
import com.re.bookmanagement.service.exception.UserNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BookingRepository bookingRepository;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }

    @Override
    @Transactional
    public User updateProfile(long userId, ProfileUpdateForm form) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

        
        user.setFullName(form.getFullName().trim());

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> searchUsers(String query, Role role, UserStatus status) {
        String search = query != null ? query.trim() : null;
        return userRepository.searchUsers(search, role, status);
    }

    @Override
    @Transactional
    public User create(UserForm form) {
        String email = form.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User();
        user.setEmail(email);
        user.setFullName(form.getFullName().trim());
        user.setRole(form.getRole());
        user.setStatus(form.getStatus());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User update(long userId, UserForm form) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

        String email = form.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyExistsException();
        }

        user.setEmail(email);
        user.setFullName(form.getFullName().trim());
        user.setRole(form.getRole());
        user.setStatus(form.getStatus());

        if (form.getPassword() != null && !form.getPassword().trim().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        }

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void delete(long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        if (bookingRepository.existsByUserId(userId)) {
            throw new UserDeleteConflictException(userId);
        }
        userRepository.deleteById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public UserForm getUserFormById(long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        UserForm form = new UserForm();
        form.setId(user.getId());
        form.setEmail(user.getEmail());
        form.setFullName(user.getFullName());
        form.setRole(user.getRole());
        form.setStatus(user.getStatus());
        return form;
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatsDTO getUserStats() {
        long total = userRepository.count();
        long staffCount = userRepository.countByRole(Role.STAFF);
        long customerCount = userRepository.countByRole(Role.CUSTOMER);
        long lockedCount = userRepository.countByStatus(UserStatus.LOCKED);
        return new UserStatsDTO(total, staffCount, customerCount, lockedCount);
    }
}

