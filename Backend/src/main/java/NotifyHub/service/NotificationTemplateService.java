package NotifyHub.service;

import NotifyHub.dto.request.CreateTemplateRequest;
import NotifyHub.dto.request.UpdateTemplateRequest;
import NotifyHub.dto.response.TemplateResponse;
import NotifyHub.entity.Application;
import NotifyHub.entity.NotificationTemplate;
import NotifyHub.entity.User;
import NotifyHub.enums.NotificationChannel;
import NotifyHub.exception.BadRequestException;
import NotifyHub.exception.DuplicateResourceException;
import NotifyHub.exception.ResourceNotFoundException;
import NotifyHub.mapper.NotificationTemplateMapper;
import NotifyHub.repository.ApplicationRepository;
import NotifyHub.repository.NotificationTemplateRepository;
import NotifyHub.repository.NotificationRepository;
import NotifyHub.repository.UserRepository;
import NotifyHub.util.TemplateEngine;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationTemplateService {

    private final NotificationTemplateRepository templateRepository;
    private final NotificationRepository notificationRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final NotificationTemplateMapper templateMapper;
    private final TemplateEngine templateEngine;

    // 1. Create template
    @Transactional
    public TemplateResponse createTemplate(
            String email,
            Long applicationId,
            CreateTemplateRequest request) {

        Application application =
                getOwnedApplication(email, applicationId);

        String name = request.getName().trim();

        validateTemplate(
                request.getChannel(),
                request.getSubject());

        if (templateRepository.existsByApplication_IdAndName(
                applicationId, name)) {

            throw new DuplicateResourceException(
                    "Template name already exists");
        }

        NotificationTemplate template =
                NotificationTemplate.builder()
                        .application(application)
                        .name(name)
                        .channel(request.getChannel())
                        .subject(request.getSubject())
                        .body(request.getBody())
                        .build();

        return templateMapper.toResponse(
                templateRepository.save(template));
    }

    // 2. Get all templates
    @Transactional(readOnly = true)
    public List<TemplateResponse> getAllTemplates(
            String email, Long applicationId) {

        getOwnedApplication(email, applicationId);

        return templateRepository
                .findByApplication_Id(applicationId)
                .stream()
                .map(templateMapper::toResponse)
                .toList();
    }

    // 3. Get template by ID
    @Transactional(readOnly = true)
    public TemplateResponse getTemplateById(
            String email,
            Long applicationId,
            Long templateId) {

        getOwnedApplication(email, applicationId);

        NotificationTemplate template =
                getTemplate(applicationId, templateId);

        return templateMapper.toResponse(template);
    }

    // 4. Update template
    @Transactional
    public TemplateResponse updateTemplate(
            String email,
            Long applicationId,
            Long templateId,
            UpdateTemplateRequest request) {

        getOwnedApplication(email, applicationId);

        NotificationTemplate template =
                getTemplate(applicationId, templateId);

        String name = request.getName().trim();

        validateTemplate(
                request.getChannel(),
                request.getSubject());

        if (templateRepository
                .existsByApplication_IdAndNameAndIdNot(
                        applicationId, name, templateId)) {

            throw new DuplicateResourceException(
                    "Template name already exists");
        }

        template.setName(name);
        template.setChannel(request.getChannel());
        template.setSubject(request.getSubject());
        template.setBody(request.getBody());

        return templateMapper.toResponse(
                templateRepository.saveAndFlush(template));
    }

    // 5. Delete template
    @Transactional
    public void deleteTemplate(
            String email,
            Long applicationId,
            Long templateId) {

        getOwnedApplication(email, applicationId);

        NotificationTemplate template =
                getTemplate(applicationId, templateId);

        if (notificationRepository.existsByTemplate_Id(templateId)) {

            throw new BadRequestException(
                    "Cannot delete a template used in notifications");
        }

        templateRepository.delete(template);
    }

    // Helper method: Validate template
    private void validateTemplate(
            NotificationChannel channel, String subject) {

        if (channel != NotificationChannel.EMAIL) {

            throw new BadRequestException(
                    "Only EMAIL channel is currently supported");
        }

        if (subject == null || subject.isBlank()) {

            throw new BadRequestException(
                    "Subject is required for email templates");
        }

        if (subject.contains("\r") || subject.contains("\n")) {

            throw new BadRequestException(
                    "Subject cannot contain line breaks");
        }
    }

    // Helper method: Verify application ownership
    private Application getOwnedApplication(
            String email, Long applicationId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));

        return applicationRepository
                .findByIdAndUser_Id(applicationId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Application not found"));
    }

    // Helper method: Find template
    private NotificationTemplate getTemplate(
            Long applicationId, Long templateId) {

        return templateRepository
                .findByIdAndApplication_Id(
                        templateId, applicationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Template not found"));
    }

    private void validateTemplate(
            NotificationChannel channel,
            String subject,
            String body) {

        if (channel != NotificationChannel.EMAIL) {

            throw new BadRequestException(
                    "Only EMAIL channel is currently supported");
        }

        if (subject == null || subject.isBlank()) {

            throw new BadRequestException(
                    "Subject is required for email templates");
        }

        if (subject.contains("\r") || subject.contains("\n")) {

            throw new BadRequestException(
                    "Subject cannot contain line breaks");
        }

        if (body == null || body.isBlank()) {

            throw new BadRequestException(
                    "Template body is required");
        }

        templateEngine.validateSyntax(subject);
        templateEngine.validateSyntax(body);
    }
}