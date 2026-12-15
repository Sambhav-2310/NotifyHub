package NotifyHub.controller;

import NotifyHub.dto.request.CreateTemplateRequest;
import NotifyHub.dto.request.UpdateTemplateRequest;
import NotifyHub.dto.response.TemplateResponse;
import NotifyHub.service.NotificationTemplateService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications/{applicationId}/templates")
@RequiredArgsConstructor
public class NotificationTemplateController {

    private final NotificationTemplateService templateService;

    // 1. Create template
    @PostMapping
    public ResponseEntity<TemplateResponse> createTemplate(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId,
            @Valid @RequestBody CreateTemplateRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(templateService.createTemplate(
                        authentication.getName(),
                        applicationId,
                        request));
    }

    // 2. Get all templates
    @GetMapping
    public ResponseEntity<List<TemplateResponse>> getAllTemplates(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId) {

        return ResponseEntity.ok(
                templateService.getAllTemplates(
                        authentication.getName(),
                        applicationId));
    }

    // 3. Get template by ID
    @GetMapping("/{templateId}")
    public ResponseEntity<TemplateResponse> getTemplateById(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId,
            @PathVariable("templateId") Long templateId) {

        return ResponseEntity.ok(
                templateService.getTemplateById(
                        authentication.getName(),
                        applicationId,
                        templateId));
    }

    // 4. Update template
    @PutMapping("/{templateId}")
    public ResponseEntity<TemplateResponse> updateTemplate(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId,
            @PathVariable("templateId") Long templateId,
            @Valid @RequestBody UpdateTemplateRequest request) {

        return ResponseEntity.ok(
                templateService.updateTemplate(
                        authentication.getName(),
                        applicationId,
                        templateId,
                        request));
    }

    // 5. Delete template
    @DeleteMapping("/{templateId}")
    public ResponseEntity<Void> deleteTemplate(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId,
            @PathVariable("templateId") Long templateId) {

        templateService.deleteTemplate(
                authentication.getName(),
                applicationId,
                templateId);

        return ResponseEntity.noContent().build();
    }
}