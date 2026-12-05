package com.tciexp.ba.user.ba.day_activity;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class UserStartDayViewModel extends ViewModel {

    private UserState userState = new UserState();
    private MutableLiveData<UserState> userStateData = new MutableLiveData<>();

    public void startDayState() {
        userState.setStartButtonVisible(false);
        userStateData.setValue(userState);
    }

    public void endDayState() {
        userState.setEndButtonVisible(false);
        userStateData.setValue(userState);
    }

    public LiveData<UserState> getUserState() {
        return userStateData;
    }
}
