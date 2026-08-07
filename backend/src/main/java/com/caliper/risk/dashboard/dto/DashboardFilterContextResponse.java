package com.caliper.risk.dashboard.dto;

public class DashboardFilterContextResponse {

    private boolean active;
    private String recommendation;
    private int selectedCustomers;
    private int totalCustomers;

    public DashboardFilterContextResponse(
            boolean active,
            String recommendation,
            int selectedCustomers,
            int totalCustomers
    ) {
        this.active = active;
        this.recommendation = recommendation;
        this.selectedCustomers = selectedCustomers;
        this.totalCustomers = totalCustomers;
    }

    public boolean isActive() {
        return active;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public int getSelectedCustomers() {
        return selectedCustomers;
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }
}
