package kz.retker.api.controller;

import kz.retker.api.dto.RankingFilter;
import kz.retker.api.dto.RankingResponse;
import kz.retker.api.dto.ScoringResultResponse;
import kz.retker.api.dto.ShortlistResponse;
import kz.retker.api.service.ScoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/scoring")
@RequiredArgsConstructor
public class ScoringController {

    private final ScoringService scoringService;

    @PostMapping("/applications/{applicationId}")
    public ScoringResultResponse scoreApplication(@PathVariable Long applicationId) {
        return scoringService.scoreApplication(applicationId);
    }

    @PostMapping("/batch")
    public List<ScoringResultResponse> scoreAllPending() {
        return scoringService.scoreAllPending();
    }

    @PostMapping("/shortlist")
    public ShortlistResponse generateShortlist(
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(required = false) Double minScore) {
        return scoringService.generateShortlist(limit, minScore);
    }

    @GetMapping("/ranking")
    public RankingResponse getRanking(RankingFilter filter) {
        return scoringService.getRanking(filter);
    }
}
