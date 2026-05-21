package com.re.bookmanagement.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BcryptTool {
    public static void main(String[] args) {
        String raw = (args != null && args.length > 0) ? args[0] : "";
        if (raw.isBlank()) {
            System.err.println("Usage: BcryptTool <rawPassword>");
            System.exit(2);
        }
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        System.out.println(enc.encode(raw));
    }
}

