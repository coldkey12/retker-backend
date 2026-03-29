package kz.retker.api.service.scoring;

import kz.retker.api.models.Applicant;
import kz.retker.api.models.ScoringResult;
import kz.retker.api.models.SubsidyApplication;

public interface ScoringEngine {

    ScoringResult score(Applicant applicant, SubsidyApplication application);

    String getModelVersion();
}
