package kz.retker.api.controller;

import kz.retker.api.dto.ApplicationRequest;
import kz.retker.api.dto.ApplicationResponse;
import kz.retker.api.models.ApplicationStatus;
import kz.retker.api.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @GetMapping
    public Page<ApplicationResponse> getAll(@PageableDefault(size = 20) Pageable pageable) {
        return applicationService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ApplicationResponse getById(@PathVariable Long id) {
        return applicationService.findById(id);
    }

    @GetMapping("/by-status")
    public Page<ApplicationResponse> getByStatus(@RequestParam ApplicationStatus status,
                                                   @PageableDefault(size = 20) Pageable pageable) {
        return applicationService.findByStatus(status, pageable);
    }

    @GetMapping("/by-applicant/{applicantId}")
    public List<ApplicationResponse> getByApplicant(@PathVariable Long applicantId) {
        return applicationService.findByApplicantId(applicantId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse create(@Valid @RequestBody ApplicationRequest request) {
        return applicationService.create(request);
    }

    @PatchMapping("/{id}/status")
    public ApplicationResponse updateStatus(@PathVariable Long id,
                                             @RequestParam ApplicationStatus status) {
        return applicationService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        applicationService.delete(id);
    }
}
