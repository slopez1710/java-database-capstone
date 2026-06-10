package com.project.back_end.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.project.back_end.models.Admin;
import com.project.back_end.services.AppService;

@RestController
@RequestMapping("${api.path}admin")
public class AdminController {

    private final AppService appService;

    public AdminController(AppService appService) {
        this.appService = appService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> adminLogin(@RequestBody Admin admin) {
        return appService.validateAdmin(admin.getUsername(), admin.getPassword());
    }
}


