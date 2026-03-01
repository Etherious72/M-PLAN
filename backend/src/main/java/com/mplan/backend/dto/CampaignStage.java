package com.mplan.backend.dto;

public class CampaignStage {
    private String key;
    private String name;
    private int weekStart;
    private int weekEnd;
    private String frequency;
    private String frequencyLabel;
    private int taskLimit;

    public CampaignStage() {
    }

    public CampaignStage(String key, String name, int weekStart, int weekEnd, String frequency,
                         String frequencyLabel, int taskLimit) {
        this.key = key;
        this.name = name;
        this.weekStart = weekStart;
        this.weekEnd = weekEnd;
        this.frequency = frequency;
        this.frequencyLabel = frequencyLabel;
        this.taskLimit = taskLimit;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public int getWeekStart() {
        return weekStart;
    }

    public int getWeekEnd() {
        return weekEnd;
    }

    public String getFrequency() {
        return frequency;
    }

    public String getFrequencyLabel() {
        return frequencyLabel;
    }

    public int getTaskLimit() {
        return taskLimit;
    }
}
