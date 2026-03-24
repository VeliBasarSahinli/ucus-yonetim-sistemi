package com.example.reference_manager.controller;

import com.example.reference_manager.dto.upload.BulkUploadType;
import com.example.reference_manager.service.BulkUploadService;
import com.example.reference_manager.util.RoleGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/bulk")
@RequiredArgsConstructor
public class BulkUploadController {

    private final BulkUploadService bulkUploadService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(
            @RequestHeader(value = "X-Role", required = false) String xRole,
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") BulkUploadType type) {
        RoleGuard.requireRole(xRole, "ROLE_ADMIN", "ROLE_OPERATOR");
        bulkUploadService.upload(file, type);
        return ResponseEntity.ok("Dosya başarıyla yüklendi ve işlendi.");
    }
}
