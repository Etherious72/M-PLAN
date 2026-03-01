package com.mplan.backend.dto;

public class UserSnapshot {
    private long id;
    private String username;
    private int totalPoints;
    private int level;
    private int survivalPoints;
    private int totalUsageSeconds;
    private String firstUseAt;
    private String createdAt;
    private RankInfo rank;
    private CampaignInfo campaign;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getSurvivalPoints() {
        return survivalPoints;
    }

    public void setSurvivalPoints(int survivalPoints) {
        this.survivalPoints = survivalPoints;
    }

    public int getTotalUsageSeconds() {
        return totalUsageSeconds;
    }

    public void setTotalUsageSeconds(int totalUsageSeconds) {
        this.totalUsageSeconds = totalUsageSeconds;
    }

    public String getFirstUseAt() {
        return firstUseAt;
    }

    public void setFirstUseAt(String firstUseAt) {
        this.firstUseAt = firstUseAt;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public RankInfo getRank() {
        return rank;
    }

    public void setRank(RankInfo rank) {
        this.rank = rank;
    }

    public CampaignInfo getCampaign() {
        return campaign;
    }

    public void setCampaign(CampaignInfo campaign) {
        this.campaign = campaign;
    }
}
