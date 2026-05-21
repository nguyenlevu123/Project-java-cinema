package com.re.bookmanagement.web;

import com.re.bookmanagement.model.entity.Role;

import java.io.Serializable;

public class SessionUser implements Serializable {
    private final Long userId;
    private final String email;
    private final String fullName;
    private final Role role;

    public SessionUser(Long userId, String email, String fullName, Role role) {
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() {
        return role;
    }
}

