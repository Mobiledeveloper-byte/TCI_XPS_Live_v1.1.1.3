package com.tciexp.ba.user.ba.day_activity;

public class UserState {

    private boolean endButtonVisible = true, startButtonVisible = true;

    public boolean isEndButtonVisible() {
        return endButtonVisible;
    }

    public void setEndButtonVisible(boolean endButtonVisible) {
        this.endButtonVisible = endButtonVisible;
    }

    public boolean isStartButtonVisible() {
        return startButtonVisible;
    }

    public void setStartButtonVisible(boolean startButtonVisible) {
        this.startButtonVisible = startButtonVisible;
    }
}
