package NotifyHub.service;

import NotifyHub.dto.request.CreateApplicationRequest;
import NotifyHub.dto.request.UpdateApplicationRequest;
import NotifyHub.dto.response.ApplicationResponse;
import NotifyHub.entity.Application;
import NotifyHub.entity.User;
import NotifyHub.enums.ApplicationStatus;
import NotifyHub.exception.ResourceNotFoundException;
import NotifyHub.mapper.ApplicationMapper;
import NotifyHub.repository.ApplicationRepository;
import NotifyHub.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final ApplicationMapper applicationMapper;

    // 1. Create application
    @Transactional
    public ApplicationResponse createApplication(
            String email, CreateApplicationRequest request) {

        User user = getUser(email);

        Application application = Application.builder()
                .user(user)
                .name(request.getName().trim())
                .description(request.getDescription())
                .status(ApplicationStatus.ACTIVE)
                .build();

        Application savedApplication =
                applicationRepository.save(application);

        return applicationMapper.toResponse(savedApplication);
    }

    // 2. Get all applications
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getAllApplications(String email) {

        User user = getUser(email);

        return applicationRepository.findByUser_Id(user.getId())
                .stream()
                .map(applicationMapper::toResponse)
                .toList();
    }

    // 3. Get application by ID
    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(
            String email, Long applicationId) {

        Application application =
                getOwnedApplication(email, applicationId);

        return applicationMapper.toResponse(application);
    }

    // 4. Update application
    @Transactional
    public ApplicationResponse updateApplication(
            String email,
            Long applicationId,
            UpdateApplicationRequest request) {

        Application application =
                getOwnedApplication(email, applicationId);

        application.setName(request.getName().trim());
        application.setDescription(request.getDescription());
        application.setStatus(request.getStatus());

        Application updatedApplication =
                applicationRepository.saveAndFlush(application);

        return applicationMapper.toResponse(updatedApplication);
    }

    // 5. Deactivate application
    @Transactional
    public void deactivateApplication(
            String email, Long applicationId) {

        Application application =
                getOwnedApplication(email, applicationId);

        application.setStatus(ApplicationStatus.INACTIVE);

        applicationRepository.save(application);
    }

    // Helper method: Find authenticated user
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    // Helper method: Verify application ownership
    private Application getOwnedApplication(
            String email, Long applicationId) {

        User user = getUser(email);

        return applicationRepository
                .findByIdAndUser_Id(applicationId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Application not found"));
    }
}