package com.caliper.risk.dto.response;

public class MacroSnapshotResponse {

    private String snapshotDate;

    private double unemploymentRate;
    private double gdpGrowthYoy;
    private double inflationYoy;
    private double fedFundsRate;
    private double yieldCurve10y2y;

    private double macroScore;
    private String macroRegime;
    private double macroMultiplier;

    public MacroSnapshotResponse(
            String snapshotDate,
            double unemploymentRate,
            double gdpGrowthYoy,
            double inflationYoy,
            double fedFundsRate,
            double yieldCurve10y2y,
            double macroScore,
            String macroRegime,
            double macroMultiplier
    ) {
        this.snapshotDate = snapshotDate;
        this.unemploymentRate = unemploymentRate;
        this.gdpGrowthYoy = gdpGrowthYoy;
        this.inflationYoy = inflationYoy;
        this.fedFundsRate = fedFundsRate;
        this.yieldCurve10y2y = yieldCurve10y2y;
        this.macroScore = macroScore;
        this.macroRegime = macroRegime;
        this.macroMultiplier = macroMultiplier;
    }

    public String getSnapshotDate() {
        return snapshotDate;
    }

    public double getUnemploymentRate() {
        return unemploymentRate;
    }

    public double getGdpGrowthYoy() {
        return gdpGrowthYoy;
    }

    public double getInflationYoy() {
        return inflationYoy;
    }

    public double getFedFundsRate() {
        return fedFundsRate;
    }

    public double getYieldCurve10y2y() {
        return yieldCurve10y2y;
    }

    public double getMacroScore() {
        return macroScore;
    }

    public String getMacroRegime() {
        return macroRegime;
    }

    public double getMacroMultiplier() {
        return macroMultiplier;
    }
}
