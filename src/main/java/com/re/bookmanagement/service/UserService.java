package com.re.bookmanagement.service;

import com.re.bookmanagement.model.dto.ProfileUpdateForm;
import com.re.bookmanagement.model.dto.UserForm;
import com.re.bookmanagement.model.dto.UserStatsDTO;
import com.re.bookmanagement.model.entity.Role;
import com.re.bookmanagement.model.entity.User;
import com.re.bookmanagement.model.entity.UserStatus;

import java.util.List;

public interface UserService {
    User getUserById(long userId);

    User updateProfile(long userId, ProfileUpdateForm form);

    List<User> getAllUsers();

    List<User> searchUsers(String query, Role role, UserStatus status);

    User create(UserForm form);

    User update(long userId, UserForm form);

    void delete(long userId);

    UserForm getUserFormById(long userId);

    UserStatsDTO getUserStats();
}
