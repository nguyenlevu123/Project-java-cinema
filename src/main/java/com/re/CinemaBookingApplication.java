package com.re;

import com.re.bookmanagement.model.entity.Role;
import com.re.bookmanagement.model.entity.User;
import com.re.bookmanagement.model.entity.UserStatus;
import com.re.bookmanagement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CinemaBookingApplication {
    public static void main(String[] args) {
        SpringApplication.run(CinemaBookingApplication.class, args);
    }

    @Bean
    public CommandLineRunner databaseInitializer(UserRepository userRepository) {
        return args -> {
            // Check or update admin@cinema.com
            userRepository.findByEmailIgnoreCase("admin@cinema.com").ifPresentOrElse(
                user -> {
                    user.setPasswordHash("123456");
                    userRepository.save(user);
                },
                () -> {
                    User admin = new User();
                    admin.setEmail("admin@cinema.com");
                    admin.setFullName("Quản trị viên");
                    admin.setPasswordHash("123456");
                    admin.setRole(Role.ADMIN);
                    admin.setStatus(UserStatus.ACTIVE);
                    userRepository.save(admin);
                }
            );

            // Check or update staff@cinema.com
            userRepository.findByEmailIgnoreCase("staff@cinema.com").ifPresentOrElse(
                user -> {
                    user.setPasswordHash("password");
                    userRepository.save(user);
                },
                () -> {
                    User staff = new User();
                    staff.setEmail("staff@cinema.com");
                    staff.setFullName("Nhân viên rạp");
                    staff.setPasswordHash("password");
                    staff.setRole(Role.STAFF);
                    staff.setStatus(UserStatus.ACTIVE);
                    userRepository.save(staff);
                }
            );

            // Check or update customer@cinema.com
            userRepository.findByEmailIgnoreCase("customer@cinema.com").ifPresentOrElse(
                user -> {
                    user.setPasswordHash("password");
                    userRepository.save(user);
                },
                () -> {
                    User customer = new User();
                    customer.setEmail("customer@cinema.com");
                    customer.setFullName("Khách hàng mẫu");
                    customer.setPasswordHash("password");
                    customer.setRole(Role.CUSTOMER);
                    customer.setStatus(UserStatus.ACTIVE);
                    userRepository.save(customer);
                }
            );
        };
    }
}

