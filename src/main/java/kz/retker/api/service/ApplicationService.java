package kz.retker.api.service;

import kz.retker.api.dto.ApplicationRequest;
import kz.retker.api.dto.ApplicationResponse;
import kz.retker.api.models.ApplicationStatus;
import kz.retker.api.models.SubsidyApplication;
import kz.retker.api.exception.ResourceNotFoundException;
import kz.retker.api.repository.SubsidyApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final SubsidyApplicationRepository applicationRepository;
    private final ApplicantService applicantService;

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> findAll(Pageable pageable) {
        return applicationRepository.findAll(pageable).map(ApplicationResponse::from);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse findById(Long id) {
        return ApplicationResponse.from(getApplication(id));
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> findByStatus(ApplicationStatus status, Pageable pageable) {
        return applicationRepository.findByStatus(status, pageable).map(ApplicationResponse::from);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> findByApplicantId(Long applicantId) {
        return applicationRepository.findByApplicantId(applicantId).stream()
                .map(ApplicationResponse::from).toList();
    }

    @Transactional
    public ApplicationResponse create(ApplicationRequest request) {
        var applicant = applicantService.getApplicant(request.getApplicantId());

        SubsidyApplication app = new SubsidyApplication();
        app.setApplicant(applicant);
        app.setProgramName(request.getProgramName());
        app.setRequestedAmount(request.getRequestedAmount());
        app.setPurpose(request.getPurpose());
        app.setPlannedUsage(request.getPlannedUsage());

        return ApplicationResponse.from(applicationRepository.save(app));
    }

    @Transactional
    public ApplicationResponse updateStatus(Long id, ApplicationStatus status) {
        SubsidyApplication app = getApplication(id);
        app.setStatus(status);
        if (status == ApplicationStatus.APPROVED || status == ApplicationStatus.REJECTED) {
            app.setReviewedAt(LocalDateTime.now());
        }
        return ApplicationResponse.from(applicationRepository.save(app));
    }

    @Transactional
    public void delete(Long id) {
        if (!applicationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Application", id);
        }
        applicationRepository.deleteById(id);
    }

    public SubsidyApplication getApplication(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application", id));
    }
}
