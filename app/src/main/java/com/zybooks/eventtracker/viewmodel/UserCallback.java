package com.zybooks.eventtracker.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.zybooks.eventtracker.apiservice.UserResponseCallback;
import com.zybooks.eventtracker.clientmodel.User;

// UserCallback: updates LiveData (preferably upon API response)
class UserCallback implements UserResponseCallback {
    private final MutableLiveData<User> mUserData;
    private final MutableLiveData<String> mMsgData;

    public UserCallback(
            @NonNull MutableLiveData<User> userData, @NonNull MutableLiveData<String> msgData)
    {
        mUserData = userData;
        mMsgData = msgData;
    }

    public void onSuccess(@NonNull User user, @NonNull String message) {
        mUserData.postValue(user);
        mMsgData.postValue(message);
    }

    public void onValidationError(@NonNull User user, @NonNull String message) {
        mUserData.postValue(user);
        mMsgData.postValue(message);
    }

    public void onError(@NonNull User user, @NonNull String message) {
        mUserData.postValue(user);
        mMsgData.postValue(message);
    }
}
