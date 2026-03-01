package com.mplan.backend.dto;

public class RankInfo {
    private int level;
    private String title;
    private int currentThreshold;
    private int nextThreshold;
    private String nextTitle;
    private int progress;

    public RankInfo() {
    }

    public RankInfo(int level, String title, int currentThreshold, int nextThreshold, String nextTitle, int progress) {
        this.level = level;
        this.title = title;
        this.currentThreshold = currentThreshold;
        this.nextThreshold = nextThreshold;
        this.nextTitle = nextTitle;
        this.progress = progress;
    }

    public int getLevel() {
        return level;
    }

    public String getTitle() {
        return title;
    }

    public int getCurrentThreshold() {
        return currentThreshold;
    }

    public int getNextThreshold() {
        return nextThreshold;
    }

    public String getNextTitle() {
        return nextTitle;
    }

    public int getProgress() {
        return progress;
    }
}
