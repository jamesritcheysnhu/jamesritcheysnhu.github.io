package com.zybooks.eventtracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.zybooks.eventtracker.backgroundservice.MessageMap;
import com.zybooks.eventtracker.apiservice.RemoteUserRepository;
import com.zybooks.eventtracker.apiservice.UserResponseCallback;
//import com.zybooks.eventtracker.dbmodel.User; // database layer
import com.zybooks.eventtracker.clientmodel.User; // domain layer

import java.util.Map;
import java.util.regex.Pattern;

// TODO: repo will be temporarily unused for an online-only experience.
//       future iterations will use repo as local offline mode storage.



public class UserViewModel extends AndroidViewModel {
    // sMsgs: possible messages for the view
    private static Messages sMsgs;

    // mResponseCallback: injects LiveData into repo; callback executes when accessing repo
    private final UserResponseCallback mResponseCallback;

    // mRemoteRepo: the remote API access point
    private final RemoteUserRepository mRemoteRepo;

    // mUserData: persistent User for interacting w/ view
    private final MutableLiveData<User> mUserData;

    // mMsgData: persistent message holder for displaying in view
    private final MutableLiveData<String> mMsgData;



    public UserViewModel(@NonNull Application app, @NonNull RemoteUserRepository remoteRepo) {
        super(app);

        if (sMsgs == null) {
            sMsgs = new Messages();
        }

        mRemoteRepo = remoteRepo;
        mUserData = new MutableLiveData<>();
        mMsgData = new MutableLiveData<>();
        mResponseCallback = new UserCallback(mUserData, mMsgData);
    }

    // userData: the User LiveData object with username and password to be sent to the repo
    public @NonNull LiveData<User> userData () {
        return mUserData;
    }

    // msgData: return a read-only LiveData message string
    public @NonNull LiveData<String> msgData () {
        return mMsgData;
    }

    // register: validate and register a new user
    public void register (@NonNull User user) {
        // local input validation - if fails, output error and return empty user
        if (!isUsername(user.username) || !isPassword(user.password)) {
            String newMsg = "";

            if (!isUsername(user.username)) {
                newMsg = sMsgs.get("toast_username_validation_error");

            }

            if (!isPassword(user.password)) {
                newMsg = newMsg
                        + ((!isUsername(user.username)) ? ";" : "")
                        + sMsgs.get("toast_password_validation_error");
            }

            mResponseCallback.onValidationError(User.createDefault(), newMsg);

            return;
        }

        mRemoteRepo.register(user, mResponseCallback);
    }

    // login: authenticate a user's username and password
    public void login (@NonNull User user) {
        // local input validation - if fails, output error and return empty user
        if (!isUsername(user.username) || !isPassword(user.password)) {
            String newMsg = "";

            if (!isUsername(user.username)) {
                newMsg = sMsgs.get("toast_username_validation_error");

            }

            if (!isPassword(user.password)) {
                newMsg = newMsg
                        + ((!isUsername(user.username)) ? "; " : "")
                        + sMsgs.get("toast_password_validation_error");
            }

            mResponseCallback.onValidationError(User.createDefault(), newMsg);

            return;
        }

        mRemoteRepo.login(user, mResponseCallback);
    }

    /**
     * https://www.geeksforgeeks.org/javascript/username-validation-in-js-regex/
     * isUsername:
     * - must be between 8 and 20 chars long
     * - must begin with a letter
     */
    private boolean isUsername (String username) {
        String pattern = "[a-zA-Z][a-zA-Z0-9_]{7,19}";

        return Pattern.matches(pattern, username);
    }

    /**
     * https://www.geeksforgeeks.org/java/how-to-validate-a-password-using-regular-expressions-in-java/
     * isPassword:
     * - contains at least 8 characters and at most 20 characters
     * - contains at least one digit
     * - contains at least one upper case alphabet
     * - contains at least one lower case alphabet
     * - contains at least one special character which includes !@#$%&*()-+=^
     * - doesn't contain any white space
     */
    private boolean isPassword (String password) {
        String pattern = "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=()-])(?=\\S+$).{8,20}";

        return Pattern.matches(pattern, password);
    }

    // Messages: stores a map of name keys and non-UI string text values
    private static class Messages implements MessageMap {
        private final Map<String, String> mMessages;

        public Messages() {
            this.mMessages = Map.of(
                    "toast_invalid_auth", "Invalid username or password",
                    "toast_unknown_error", "Unknown error",
                    "toast_username_validation_error", "username: between 8 and 20 characters, and start with a letter",
                    "toast_password_validation_error", "password: between 8 and 20 characters (alpha, numeric, & symbols [@#$%^&-+=()])"
            );
        }

        public String get(String key) {
            return mMessages.get(key);
        }
    }
}
