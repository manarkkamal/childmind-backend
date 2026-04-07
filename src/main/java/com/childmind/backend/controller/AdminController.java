package com.childmind.backend.controller;

import com.childmind.backend.dto.response.SpecialistResponse;
import com.childmind.backend.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PutMapping("/specialists/{specialistId}/verify")
    public ResponseEntity<SpecialistResponse> verifySpecialist(
            @PathVariable UUID specialistId) {
        return ResponseEntity.ok(adminService.verifySpecialist(specialistId));
    }

    @GetMapping("/specialists/unverified")
    public ResponseEntity<List<SpecialistResponse>> getUnverifiedSpecialists() {
        return ResponseEntity.ok(adminService.getUnverifiedSpecialists());
    }
}