package com.re.bookmanagement.service;

import com.re.bookmanagement.model.dto.LoginForm;
import com.re.bookmanagement.model.dto.RegisterForm;
import com.re.bookmanagement.web.SessionUser;

public interface AuthService {
    void register(RegisterForm form);

    SessionUser login(LoginForm form);
}

