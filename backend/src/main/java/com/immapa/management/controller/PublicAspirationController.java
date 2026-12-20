package com.immapa.management.controller;

import com.immapa.management.dto.aspiration.AspirationResponse;
import com.immapa.management.dto.aspiration.PublicAspirationFormResponse;
import com.immapa.management.dto.aspiration.PublicAspirationSubmitRequest;
import com.immapa.management.dto.common.ApiResponse;
import com.immapa.management.service.AspirationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/aspirations")
@RequiredArgsConstructor
public class PublicAspirationController {

    private final AspirationService aspirationService;

    @GetMapping("/forms/{token}")
    public ResponseEntity<ApiResponse<PublicAspirationFormResponse>> getPublicForm(@PathVariable String token) {
        PublicAspirationFormResponse response = aspirationService.getPublicForm(token);
        return ResponseEntity.ok(ApiResponse.ok("Formulir aspirasi publik berhasil diambil.", response));
    }

    @PostMapping("/forms/{token}/submit")
    public ResponseEntity<ApiResponse<AspirationResponse>> submitPublicAspiration(
            @PathVariable String token,
            @Valid @RequestBody PublicAspirationSubmitRequest request
    ) {
        AspirationResponse response = aspirationService.submitPublicAspiration(token, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Aspirasi berhasil dikirim.", response));
    }
}
