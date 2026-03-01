package com.mplan.backend.dto;

public class CampaignInfo {
    private String firstUseAt;
    private long dayIndex;
    private long dayNumber;
    private long weekIndex;
    private long weekNumber;
    private CampaignStage stage;
    private boolean canCreateTask;
    private int currentWindowCreated;
    private String nextAvailableAt;

    public String getFirstUseAt() {
        return firstUseAt;
    }

    public void setFirstUseAt(String firstUseAt) {
        this.firstUseAt = firstUseAt;
    }

    public long getDayIndex() {
        return dayIndex;
    }

    public void setDayIndex(long dayIndex) {
        this.dayIndex = dayIndex;
    }

    public long getDayNumber() {
        return dayNumber;
    }

    public void setDayNumber(long dayNumber) {
        this.dayNumber = dayNumber;
    }

    public long getWeekIndex() {
        return weekIndex;
    }

    public void setWeekIndex(long weekIndex) {
        this.weekIndex = weekIndex;
    }

    public long getWeekNumber() {
        return weekNumber;
    }

    public void setWeekNumber(long weekNumber) {
        this.weekNumber = weekNumber;
    }

    public CampaignStage getStage() {
        return stage;
    }

    public void setStage(CampaignStage stage) {
        this.stage = stage;
    }

    public boolean isCanCreateTask() {
        return canCreateTask;
    }

    public void setCanCreateTask(boolean canCreateTask) {
        this.canCreateTask = canCreateTask;
    }

    public int getCurrentWindowCreated() {
        return currentWindowCreated;
    }

    public void setCurrentWindowCreated(int currentWindowCreated) {
        this.currentWindowCreated = currentWindowCreated;
    }

    public String getNextAvailableAt() {
        return nextAvailableAt;
    }

    public void setNextAvailableAt(String nextAvailableAt) {
        this.nextAvailableAt = nextAvailableAt;
    }
}
