package kz.retker.api.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "scoring_results")
@Getter
@Setter
@NoArgsConstructor
public class ScoringResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private SubsidyApplication application;

    @Column(nullable = false)
    private Double totalScore;

    private Integer rank;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Recommendation recommendation;

    @Column(nullable = false)
    private String modelVersion;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @OneToMany(mappedBy = "scoringResult", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("weight DESC")
    private List<ScoreBreakdown> breakdowns = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime scoredAt = LocalDateTime.now();

    public void addBreakdown(ScoreBreakdown breakdown) {
        breakdowns.add(breakdown);
        breakdown.setScoringResult(this);
    }
}
