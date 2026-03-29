package kz.retker.api.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "score_breakdowns")
@Getter
@Setter
@NoArgsConstructor
public class ScoreBreakdown {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scoring_result_id", nullable = false)
    private ScoringResult scoringResult;

    @Column(nullable = false)
    private String criterionName;

    @Column(nullable = false)
    private Double weight;

    @Column(nullable = false)
    private Double rawValue;

    @Column(nullable = false)
    private Double normalizedScore;

    @Column(nullable = false)
    private Double weightedContribution;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;
}
