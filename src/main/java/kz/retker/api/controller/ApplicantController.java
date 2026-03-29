package kz.retker.api.controller;

import kz.retker.api.dto.ApplicantRequest;
import kz.retker.api.dto.ApplicantResponse;
import kz.retker.api.service.ApplicantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applicants")
@RequiredArgsConstructor
public class ApplicantController {

    private final ApplicantService applicantService;

    @GetMapping
    public Page<ApplicantResponse> getAll(@PageableDefault(size = 20) Pageable pageable) {
        return applicantService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ApplicantResponse getById(@PathVariable Long id) {
        return applicantService.findById(id);
    }

    @GetMapping("/by-region")
    public Page<ApplicantResponse> getByRegion(@RequestParam String region,
                                                @PageableDefault(size = 20) Pageable pageable) {
        return applicantService.findByRegion(region, pageable);
    }

    @GetMapping("/regions")
    public List<String> getRegions() {
        return applicantService.getAllRegions();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicantResponse create(@Valid @RequestBody ApplicantRequest request) {
        return applicantService.create(request);
    }

    @PutMapping("/{id}")
    public ApplicantResponse update(@PathVariable Long id,
                                     @Valid @RequestBody ApplicantRequest request) {
        return applicantService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        applicantService.delete(id);
    }
}
