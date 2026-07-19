package com.caliper.risk.customer.dto;

public class CustomerRiskPredictionResponse {

    private int customerId;
    private double limitBal;
    private int age;

    private int actualDefaultNextMonth;

    private double baseDefaultProbability;
    private String riskBand;
    private String decisionRecommendation;

    private String macroRegime;
    private double macroScore;
    private double macroMultiplier;

    private double macroAdjustedDefaultProbability;
    private double macroPdChange;
    private String macroAdjustedRiskBand;
    private String macroAdjustedRecommendation;

    private double baselineDefaultProbability;
    private double recoveryDefaultProbability;
    private double mildStressDefaultProbability;
    private double severeStressDefaultProbability;

    public CustomerRiskPredictionResponse(
            int customerId,
            double limitBal,
            int age,
            int actualDefaultNextMonth,
            double baseDefaultProbability,
            String riskBand,
            String decisionRecommendation,
            String macroRegime,
            double macroScore,
            double macroMultiplier,
            double macroAdjustedDefaultProbability,
            double macroPdChange,
            String macroAdjustedRiskBand,
            String macroAdjustedRecommendation,
            double baselineDefaultProbability,
            double recoveryDefaultProbability,
            double mildStressDefaultProbability,
            double severeStressDefaultProbability
    ) {
        this.customerId = customerId;
        this.limitBal = limitBal;
        this.age = age;
        this.actualDefaultNextMonth = actualDefaultNextMonth;
        this.baseDefaultProbability = baseDefaultProbability;
        this.riskBand = riskBand;
        this.decisionRecommendation = decisionRecommendation;
        this.macroRegime = macroRegime;
        this.macroScore = macroScore;
        this.macroMultiplier = macroMultiplier;
        this.macroAdjustedDefaultProbability = macroAdjustedDefaultProbability;
        this.macroPdChange = macroPdChange;
        this.macroAdjustedRiskBand = macroAdjustedRiskBand;
        this.macroAdjustedRecommendation = macroAdjustedRecommendation;
        this.baselineDefaultProbability = baselineDefaultProbability;
        this.recoveryDefaultProbability = recoveryDefaultProbability;
        this.mildStressDefaultProbability = mildStressDefaultProbability;
        this.severeStressDefaultProbability = severeStressDefaultProbability;
    }

    public int getCustomerId() {
        return customerId;
    }

    public double getLimitBal() {
        return limitBal;
    }

    public int getAge() {
        return age;
    }

    public int getActualDefaultNextMonth() {
        return actualDefaultNextMonth;
    }

    public double getBaseDefaultProbability() {
        return baseDefaultProbability;
    }

    public String getRiskBand() {
        return riskBand;
    }

    public String getDecisionRecommendation() {
        return decisionRecommendation;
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

    public double getBaselineDefaultProbability() {
        return baselineDefaultProbability;
    }

    public double getRecoveryDefaultProbability() {
        return recoveryDefaultProbability;
    }

    public double getMildStressDefaultProbability() {
        return mildStressDefaultProbability;
    }

    public double getSevereStressDefaultProbability() {
        return severeStressDefaultProbability;
    }
}
