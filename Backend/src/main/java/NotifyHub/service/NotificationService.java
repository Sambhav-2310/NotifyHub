package NotifyHub.service;

import NotifyHub.dto.request.SendNotificationRequest;
import NotifyHub.dto.response.NotificationResponse;
import NotifyHub.entity.Application;
import NotifyHub.entity.Notification;
import NotifyHub.entity.NotificationTemplate;
import NotifyHub.enums.ApplicationStatus;
import NotifyHub.enums.NotificationChannel;
import NotifyHub.enums.NotificationStatus;
import NotifyHub.exception.BadRequestException;
import NotifyHub.exception.ResourceNotFoundException;
import NotifyHub.mapper.NotificationMapper;
import NotifyHub.repository.ApplicationRepository;
import NotifyHub.repository.NotificationRepository;
import NotifyHub.repository.NotificationTemplateRepository;
import NotifyHub.util.TemplateEngine;

import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationTemplateRepository templateRepository;
    private final NotificationMapper notificationMapper;
    private final TemplateEngine templateEngine;
    private final EmailService emailService;
    private final TransactionTemplate transactionTemplate;

    public NotificationService(
            NotificationRepository notificationRepository,
            ApplicationRepository applicationRepository,
            NotificationTemplateRepository templateRepository,
            NotificationMapper notificationMapper,
            TemplateEngine templateEngine,
            EmailService emailService,
            PlatformTransactionManager transactionManager) {

        this.notificationRepository = notificationRepository;
        this.applicationRepository = applicationRepository;
        this.templateRepository = templateRepository;
        this.notificationMapper = notificationMapper;
        this.templateEngine = templateEngine;
        this.emailService = emailService;

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);
    }

    // 1. Send notification
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public NotificationResponse sendNotification(
            Long applicationId,
            SendNotificationRequest request) {

        // Create and persist PENDING notification
        NotificationResponse notification =
                transactionTemplate.execute(status ->
                        createNotification(applicationId, request));

        // Update status to PROCESSING
        updateStatus(
                applicationId,
                notification.getId(),
                NotificationStatus.PROCESSING,
                null);

        // Send actual email
        try {

            emailService.sendEmail(
                    notification.getRecipient(),
                    notification.getSubject(),
                    notification.getMessage());

        } catch (MailException e) {

            return updateStatus(
                    applicationId,
                    notification.getId(),
                    NotificationStatus.FAILED,
                    "Email submission failed");
        }

        // SMTP server accepted the email
        return updateStatus(
                applicationId,
                notification.getId(),
                NotificationStatus.SENT,
                null);
    }

    // 2. Create notification record
    private NotificationResponse createNotification(
            Long applicationId,
            SendNotificationRequest request) {

        Application application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Application not found"));

        if (application.getStatus() != ApplicationStatus.ACTIVE) {
            throw new BadRequestException(
                    "Application is inactive");
        }

        NotificationTemplate template = null;

        String subject;
        String message;

        // Template-based notification
        if (request.getTemplateId() != null) {

            if (request.getSubject() != null ||
                    request.getMessage() != null) {

                throw new BadRequestException(
                        "Do not provide subject or message with a template");
            }

            template = templateRepository
                    .findByIdAndApplication_Id(
                            request.getTemplateId(),
                            applicationId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Template not found"));

            if (template.getChannel() != NotificationChannel.EMAIL) {
                throw new BadRequestException(
                        "Only EMAIL channel is supported");
            }

            subject = templateEngine.render(
                    template.getSubject(),
                    request.getVariables());

            message = templateEngine.render(
                    template.getBody(),
                    request.getVariables());

        } else {

            // Direct notification
            if (request.getVariables() != null) {
                throw new BadRequestException(
                        "Template variables require a template ID");
            }

            subject = request.getSubject();
            message = request.getMessage();
        }

        validateContent(subject, message);

        Notification notification = Notification.builder()
                .application(application)
                .template(template)
                .recipient(request.getRecipient())
                .channel(NotificationChannel.EMAIL)
                .subject(subject)
                .message(message)
                .status(NotificationStatus.PENDING)
                .retryCount(0)
                .build();

        return notificationMapper.toResponse(
                notificationRepository.saveAndFlush(notification));
    }

    // 3. Update notification status
    private NotificationResponse updateStatus(
            Long applicationId,
            Long notificationId,
            NotificationStatus status,
            String errorMessage) {

        return transactionTemplate.execute(transaction -> {

            Notification notification = notificationRepository
                    .findByIdAndApplication_Id(
                            notificationId, applicationId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Notification not found"));

            notification.setStatus(status);
            notification.setErrorMessage(errorMessage);

            if (status == NotificationStatus.SENT) {
                notification.setSentAt(
                        LocalDateTime.now(ZoneOffset.UTC));
            }

            return notificationMapper.toResponse(
                    notificationRepository.saveAndFlush(notification));
        });
    }

    // 4. Validate final email content
    private void validateContent(String subject, String message) {

        if (subject == null || subject.isBlank()) {
            throw new BadRequestException("Subject is required");
        }

        if (subject.length() > 255) {
            throw new BadRequestException("Subject is too long");
        }

        if (subject.contains("\r") || subject.contains("\n")) {
            throw new BadRequestException(
                    "Subject cannot contain line breaks");
        }

        if (message == null || message.isBlank()) {
            throw new BadRequestException("Message is required");
        }

        if (message.length() > 10000) {
            throw new BadRequestException("Message is too long");
        }
    }
}