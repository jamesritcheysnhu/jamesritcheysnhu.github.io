package com.zybooks.eventtracker.view;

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
        mUserData.setValue(user);
        mMsgData.setValue(message);
    }

    public void onValidationError(@NonNull User user, @NonNull String message) {
        mUserData.setValue(user);
        mMsgData.setValue(message);
    }

    public void onError(@NonNull User user, @NonNull String message) {
        mUserData.setValue(user);
        mMsgData.setValue(message);
    }
}
