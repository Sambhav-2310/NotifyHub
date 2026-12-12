package NotifyHub.controller;

import NotifyHub.dto.request.CreateApplicationRequest;
import NotifyHub.dto.request.UpdateApplicationRequest;
import NotifyHub.dto.response.ApplicationResponse;
import NotifyHub.service.ApplicationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    // 1. Create application
    @PostMapping
    public ResponseEntity<ApplicationResponse> createApplication(
            Authentication authentication,
            @Valid @RequestBody CreateApplicationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.createApplication(
                        authentication.getName(), request));
    }

    // 2. Get all applications
    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getAllApplications(
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getAllApplications(
                        authentication.getName()));
    }

    // 3. Get application by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(
            Authentication authentication,
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                applicationService.getApplicationById(
                        authentication.getName(), id));
    }

    // 4. Update application
    @PutMapping("/{id}")
    public ResponseEntity<ApplicationResponse> updateApplication(
            Authentication authentication,
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateApplicationRequest request) {

        return ResponseEntity.ok(
                applicationService.updateApplication(
                        authentication.getName(), id, request));
    }

    // 5. Deactivate application
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateApplication(
            Authentication authentication,
            @PathVariable("id") Long id) {

        applicationService.deactivateApplication(
                authentication.getName(), id);

        return ResponseEntity.noContent().build();
    }
}