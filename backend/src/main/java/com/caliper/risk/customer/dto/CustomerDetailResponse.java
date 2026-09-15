package com.caliper.risk.customer.dto;

import java.time.LocalDate;
import java.util.List;

public class CustomerDetailResponse {

    private int customerId;
    private double limitBalance;
    private int sex;
    private int education;
    private int marriage;
    private int age;
    private int actualDefaultNextMonth;
    private int predictedDefault;

    private double baseDefaultProbability;
    private String baseRiskBand;
    private String baseRecommendation;

    private LocalDate macroSnapshotDate;
    private String macroRegime;
    private double macroScore;
    private double macroMultiplier;

    private double macroAdjustedDefaultProbability;
    private double macroPdChange;
    private String macroAdjustedRiskBand;
    private String macroAdjustedRecommendation;

    private List<CustomerScenarioResponse> scenarios;

    public CustomerDetailResponse(
            int customerId,
            double limitBalance,
            int sex,
            int education,
            int marriage,
            int age,
            int actualDefaultNextMonth,
            int predictedDefault,
            double baseDefaultProbability,
            String baseRiskBand,
            String baseRecommendation,
            LocalDate macroSnapshotDate,
            String macroRegime,
            double macroScore,
            double macroMultiplier,
            double macroAdjustedDefaultProbability,
            double macroPdChange,
            String macroAdjustedRiskBand,
            String macroAdjustedRecommendation,
            List<CustomerScenarioResponse> scenarios
    ) {
        this.customerId = customerId;
        this.limitBalance = limitBalance;
        this.sex = sex;
        this.education = education;
        this.marriage = marriage;
        this.age = age;
        this.actualDefaultNextMonth = actualDefaultNextMonth;
        this.predictedDefault = predictedDefault;
        this.baseDefaultProbability = baseDefaultProbability;
        this.baseRiskBand = baseRiskBand;
        this.baseRecommendation = baseRecommendation;
        this.macroSnapshotDate = macroSnapshotDate;
        this.macroRegime = macroRegime;
        this.macroScore = macroScore;
        this.macroMultiplier = macroMultiplier;
        this.macroAdjustedDefaultProbability =
                macroAdjustedDefaultProbability;
        this.macroPdChange = macroPdChange;
        this.macroAdjustedRiskBand = macroAdjustedRiskBand;
        this.macroAdjustedRecommendation =
                macroAdjustedRecommendation;
        this.scenarios = scenarios;
    }

    public int getCustomerId() {
        return customerId;
    }

    public double getLimitBalance() {
        return limitBalance;
    }

    public int getSex() {
        return sex;
    }

    public int getEducation() {
        return education;
    }

    public int getMarriage() {
        return marriage;
    }

    public int getAge() {
        return age;
    }

    public int getActualDefaultNextMonth() {
        return actualDefaultNextMonth;
    }

    public int getPredictedDefault() {
        return predictedDefault;
    }

    public double getBaseDefaultProbability() {
        return baseDefaultProbability;
    }

    public String getBaseRiskBand() {
        return baseRiskBand;
    }

    public String getBaseRecommendation() {
        return baseRecommendation;
    }

    public LocalDate getMacroSnapshotDate() {
        return macroSnapshotDate;
    }

    public String getMacroRegime() {
        return macroRegime;
    }

    public double getMacroScore() {
        return macroScore;
    }

    public double getMacroMultiplier() {
        return macroMultiplier;
    }

    public double getMacroAdjustedDefaultProbability() {
        return macroAdjustedDefaultProbability;
    }

    public double getMacroPdChange() {
        return macroPdChange;
    }

    public String getMacroAdjustedRiskBand() {
        return macroAdjustedRiskBand;
    }

    public String getMacroAdjustedRecommendation() {
        return macroAdjustedRecommendation;
    }

    public List<CustomerScenarioResponse> getScenarios() {
        return scenarios;
    }
}
