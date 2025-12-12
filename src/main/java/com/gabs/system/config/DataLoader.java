package com.gabs.system.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.gabs.system.dto.UserRequest;
import com.gabs.system.service.UserService;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserService userService;

    public DataLoader(UserService userService) {
        this.userService = userService;
    }

    @Override
public void run(String... args) throws Exception {
    if (userService.findByUsername("user").isEmpty()) {
        UserRequest req = new UserRequest();
        req.setUsername("user");
        req.setPassword("user");
        req.setRole("USER");
        userService.create(req);
        System.out.println("Created default USER: user / user");
    }

    if (userService.findByUsername("admin").isEmpty()) {
        UserRequest req = new UserRequest();
        req.setUsername("admin");
        req.setPassword("admin123");
        req.setRole("ADMIN");
        userService.create(req);
        System.out.println("Created default ADMIN: admin / admin123");
    }
}

}
