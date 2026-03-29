package kz.retker.api.service.scoring;

import kz.retker.api.models.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

@Component
@Profile("!test")
public class WeightedScoringEngine implements ScoringEngine {

    private static final String MODEL_VERSION = "v1.0.0-weighted";

    private static final LinkedHashMap<String, Double> CRITERIA_WEIGHTS = new LinkedHashMap<>();

    static {
        CRITERIA_WEIGHTS.put("LAND_AREA", 0.12);
        CRITERIA_WEIGHTS.put("YEARS_IN_OPERATION", 0.10);
        CRITERIA_WEIGHTS.put("FINANCIAL_HEALTH", 0.15);
        CRITERIA_WEIGHTS.put("EMPLOYEE_COUNT", 0.08);
        CRITERIA_WEIGHTS.put("SUBSIDY_HISTORY", 0.15);
        CRITERIA_WEIGHTS.put("COMPLIANCE", 0.10);
        CRITERIA_WEIGHTS.put("PRODUCTION_EFFICIENCY", 0.10);
        CRITERIA_WEIGHTS.put("MODERNIZATION", 0.10);
        CRITERIA_WEIGHTS.put("DEBT_RATIO", 0.10);
    }

    @Override
    public String getModelVersion() {
        return MODEL_VERSION;
    }

    @Override
    public ScoringResult score(Applicant applicant, SubsidyApplication application) {
        ScoringResult result = new ScoringResult();
        result.setApplication(application);
        result.setModelVersion(MODEL_VERSION);
        result.setScoredAt(LocalDateTime.now());

        double totalScore = 0.0;

        for (var entry : CRITERIA_WEIGHTS.entrySet()) {
            ScoreBreakdown breakdown = evaluateCriterion(entry.getKey(), entry.getValue(), applicant);
            result.addBreakdown(breakdown);
            totalScore += breakdown.getWeightedContribution();
        }

        result.setTotalScore(round(totalScore));
        result.setRecommendation(determineRecommendation(totalScore));
        result.setSummary(generateSummary(applicant, totalScore, result.getRecommendation()));

        return result;
    }

    private ScoreBreakdown evaluateCriterion(String criterion, double weight, Applicant a) {
        double rawValue;
        double normalizedScore;
        String explanation;

        switch (criterion) {
            case "LAND_AREA" -> {
                rawValue = a.getLandAreaHectares();
                normalizedScore = scoreLandArea(rawValue);
                explanation = formatLandArea(rawValue, normalizedScore);
            }
            case "YEARS_IN_OPERATION" -> {
                rawValue = a.getYearsInOperation();
                normalizedScore = scoreYears((int) rawValue);
                explanation = formatYears((int) rawValue, normalizedScore);
            }
            case "FINANCIAL_HEALTH" -> {
                rawValue = a.getAnnualRevenue();
                normalizedScore = scoreFinancialHealth(a);
                explanation = formatFinancial(a, normalizedScore);
            }
            case "EMPLOYEE_COUNT" -> {
                rawValue = a.getEmployeeCount();
                normalizedScore = scoreEmployees((int) rawValue);
                explanation = formatEmployees((int) rawValue, a.getLandAreaHectares(), normalizedScore);
            }
            case "SUBSIDY_HISTORY" -> {
                rawValue = a.getPreviousSubsidyRepaymentRate() * 100;
                normalizedScore = scoreSubsidyHistory(a);
                explanation = formatSubsidy(a, normalizedScore);
            }
            case "COMPLIANCE" -> {
                rawValue = a.getComplianceViolationCount();
                normalizedScore = scoreCompliance((int) rawValue);
                explanation = formatCompliance((int) rawValue, normalizedScore);
            }
            case "PRODUCTION_EFFICIENCY" -> {
                rawValue = getProductionValue(a);
                normalizedScore = scoreProduction(a);
                explanation = formatProduction(a, normalizedScore);
            }
            case "MODERNIZATION" -> {
                rawValue = a.getModernEquipmentCount();
                normalizedScore = scoreModernization(a);
                explanation = formatModernization(a, normalizedScore);
            }
            case "DEBT_RATIO" -> {
                rawValue = calculateDebtRatio(a);
                normalizedScore = scoreDebtRatio(rawValue);
                explanation = formatDebt(rawValue, normalizedScore);
            }
            default -> {
                rawValue = 0;
                normalizedScore = 0;
                explanation = "Unknown criterion";
            }
        }

        double weightedContribution = round(normalizedScore * weight);

        ScoreBreakdown b = new ScoreBreakdown();
        b.setCriterionName(criterion);
        b.setWeight(weight);
        b.setRawValue(round(rawValue));
        b.setNormalizedScore(round(normalizedScore));
        b.setWeightedContribution(weightedContribution);
        b.setExplanation(explanation);
        return b;
    }

    private double scoreLandArea(double hectares) {
        if (hectares <= 0) return 5;
        if (hectares <= 10) return 20 + (hectares / 10.0) * 25;
        if (hectares <= 100) return 45 + ((hectares - 10) / 90.0) * 25;
        if (hectares <= 500) return 70 + ((hectares - 100) / 400.0) * 20;
        return Math.min(100, 90 + ((hectares - 500) / 1000.0) * 10);
    }

    private double scoreYears(int years) {
        if (years <= 0) return 10;
        if (years <= 2) return 25;
        if (years <= 5) return 45;
        if (years <= 10) return 65;
        if (years <= 20) return 82;
        return 95;
    }

    private double scoreFinancialHealth(Applicant a) {
        double rph = a.getLandAreaHectares() > 0 ? a.getAnnualRevenue() / a.getLandAreaHectares() : 0;
        if (rph <= 0) return 5;
        if (rph <= 50_000) return 25;
        if (rph <= 150_000) return 50;
        if (rph <= 400_000) return 72;
        if (rph <= 800_000) return 88;
        return 96;
    }

    private double scoreEmployees(int count) {
        if (count <= 0) return 10;
        if (count <= 3) return 30;
        if (count <= 10) return 50;
        if (count <= 30) return 70;
        if (count <= 100) return 85;
        return 95;
    }

    private double scoreSubsidyHistory(Applicant a) {
        if (a.getPreviousSubsidyCount() == 0) return 50;
        double repayment = a.getPreviousSubsidyRepaymentRate();
        if (repayment >= 0.95) return 95;
        if (repayment >= 0.85) return 78;
        if (repayment >= 0.70) return 55;
        if (repayment >= 0.50) return 35;
        return 15;
    }

    private double scoreCompliance(int violations) {
        if (violations == 0) return 100;
        if (violations == 1) return 70;
        if (violations <= 3) return 40;
        if (violations <= 5) return 20;
        return 5;
    }

    private double scoreProduction(Applicant a) {
        double value = getProductionValue(a);
        if (value <= 0) return 10;

        if (a.getFarmType() == FarmType.CROP || a.getFarmType() == FarmType.MIXED) {
            double yph = a.getLandAreaHectares() > 0 ? a.getCropYieldTonnes() / a.getLandAreaHectares() : 0;
            if (yph <= 0.5) return 20;
            if (yph <= 2.0) return 45;
            if (yph <= 5.0) return 70;
            return 90;
        }

        if (a.getLivestockCount() != null) {
            if (a.getLivestockCount() <= 10) return 25;
            if (a.getLivestockCount() <= 50) return 50;
            if (a.getLivestockCount() <= 200) return 72;
            return 90;
        }

        return 40;
    }

    private double scoreModernization(Applicant a) {
        double score = 20;
        score += Math.min(30, a.getModernEquipmentCount() * 8);
        if (a.getHasIrrigation()) score += 20;
        if (a.getOrganicCertified()) score += 15;
        if (a.getExportCapable()) score += 15;
        return Math.min(100, score);
    }

    private double scoreDebtRatio(double ratio) {
        if (ratio <= 0) return 100;
        if (ratio <= 0.1) return 90;
        if (ratio <= 0.3) return 72;
        if (ratio <= 0.5) return 50;
        if (ratio <= 0.8) return 28;
        return 10;
    }

    private double getProductionValue(Applicant a) {
        double value = 0;
        if (a.getCropYieldTonnes() != null) value += a.getCropYieldTonnes();
        if (a.getLivestockCount() != null) value += a.getLivestockCount();
        return value;
    }

    private double calculateDebtRatio(Applicant a) {
        return a.getAnnualRevenue() > 0
                ? a.getOutstandingDebtAmount() / a.getAnnualRevenue()
                : (a.getOutstandingDebtAmount() > 0 ? 1.0 : 0.0);
    }

    private Recommendation determineRecommendation(double score) {
        if (score >= 80) return Recommendation.HIGHLY_RECOMMENDED;
        if (score >= 60) return Recommendation.RECOMMENDED;
        if (score >= 40) return Recommendation.NEUTRAL;
        return Recommendation.NOT_RECOMMENDED;
    }

    private String generateSummary(Applicant a, double score, Recommendation rec) {
        String size = a.getLandAreaHectares() > 100 ? "large-scale" :
                a.getLandAreaHectares() > 20 ? "medium-sized" : "small";
        return String.format(
                "%s is a %s %s farm in %s region with %d years of operation. " +
                "Total score: %.1f/100. Recommendation: %s.",
                a.getBusinessName(), size, a.getFarmType().name().toLowerCase(),
                a.getRegion(), a.getYearsInOperation(), score,
                rec.name().replace("_", " ").toLowerCase());
    }

    private String formatLandArea(double hectares, double score) {
        String cat = hectares > 100 ? "large" : hectares > 20 ? "medium" : "small";
        return String.format("Land area of %.1f hectares classifies as a %s farm (score: %.0f/100)", hectares, cat, score);
    }

    private String formatYears(int years, double score) {
        String lvl = years > 10 ? "well-established" : years > 5 ? "established" : years > 2 ? "developing" : "new";
        return String.format("%d years of operation — %s producer (score: %.0f/100)", years, lvl, score);
    }

    private String formatFinancial(Applicant a, double score) {
        double rph = a.getLandAreaHectares() > 0 ? a.getAnnualRevenue() / a.getLandAreaHectares() : 0;
        return String.format("Annual revenue %.0f KZT across %.1f hectares = %.0f KZT/hectare productivity (score: %.0f/100)",
                a.getAnnualRevenue(), a.getLandAreaHectares(), rph, score);
    }

    private String formatEmployees(int count, double hectares, double score) {
        return String.format("%d employees for %.1f hectares of farmland (score: %.0f/100)", count, hectares, score);
    }

    private String formatSubsidy(Applicant a, double score) {
        if (a.getPreviousSubsidyCount() == 0)
            return String.format("No previous subsidies — first-time applicant, neutral baseline (score: %.0f/100)", score);
        return String.format("%d previous subsidies totaling %.0f KZT with %.0f%% repayment rate (score: %.0f/100)",
                a.getPreviousSubsidyCount(), a.getPreviousSubsidyTotalAmount(),
                a.getPreviousSubsidyRepaymentRate() * 100, score);
    }

    private String formatCompliance(int violations, double score) {
        if (violations == 0) return String.format("Clean compliance record — no violations found (score: %.0f/100)", score);
        return String.format("%d compliance violation(s) on record (score: %.0f/100)", violations, score);
    }

    private String formatProduction(Applicant a, double score) {
        StringBuilder sb = new StringBuilder();
        if (a.getCropYieldTonnes() != null && a.getCropYieldTonnes() > 0) {
            double yph = a.getLandAreaHectares() > 0 ? a.getCropYieldTonnes() / a.getLandAreaHectares() : 0;
            sb.append(String.format("Crop yield: %.1f tonnes (%.2f t/ha). ", a.getCropYieldTonnes(), yph));
        }
        if (a.getLivestockCount() != null && a.getLivestockCount() > 0)
            sb.append(String.format("Livestock: %d head. ", a.getLivestockCount()));
        if (sb.isEmpty()) sb.append("No production data provided. ");
        sb.append(String.format("(score: %.0f/100)", score));
        return sb.toString();
    }

    private String formatModernization(Applicant a, double score) {
        List<String> features = new ArrayList<>();
        features.add(a.getModernEquipmentCount() + " modern equipment units");
        if (a.getHasIrrigation()) features.add("irrigation system");
        if (a.getOrganicCertified()) features.add("organic certification");
        if (a.getExportCapable()) features.add("export capability");
        return String.format("%s (score: %.0f/100)", String.join(", ", features), score);
    }

    private String formatDebt(double ratio, double score) {
        String level = ratio <= 0.1 ? "low" : ratio <= 0.3 ? "moderate" : ratio <= 0.5 ? "elevated" : "high";
        return String.format("Debt-to-revenue ratio: %.1f%% — %s risk level (score: %.0f/100)", ratio * 100, level, score);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
