package com.zybooks.eventtracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.zybooks.eventtracker.backgroundservice.MessageMap;
import com.zybooks.eventtracker.apiservice.RemoteUserRepository;
import com.zybooks.eventtracker.apiservice.UserResponseCallback;
//import com.zybooks.eventtracker.dbmodel.User; // database layer
import com.zybooks.eventtracker.clientmodel.User; // domain layer

import java.util.Map;
import java.util.regex.Pattern;

// TODO: repo will be temporarily unused for an online-only experience.
//       future iterations will use repo as local offline mode storage.

// TODO: validation (failure in particular) shouldn't fall under exceptional conditions
public class UserViewModel extends AndroidViewModel {
    // sResponseCallback: injects LiveData into repo; callback executes when accessing repo
    private static UserResponseCallback sResponseCallback;

    // mRemoteRepo: the remote API access point
    private static RemoteUserRepository mRemoteRepo;

    // sMsgs: possible messages for the view
    private static Messages sMsgs;

    public UserViewModel(
            @NonNull Application app,
            @NonNull RemoteUserRepository remoteRepo,
            @NonNull UserResponseCallback userCallback)
    {
        super(app);

        mRemoteRepo = remoteRepo;

        if (sMsgs == null) {
            sMsgs = new Messages();
        }

        if (sResponseCallback == null) {
            sResponseCallback = userCallback;
        }
    }

    public void register(@NonNull User user) {
        // local input validation - if fails, output error and return empty user
        //if (!isUsername(user.username) || !isPassword(user.password)) {
        if (user.username.isEmpty() || user.password.isEmpty()) {
            sResponseCallback.onValidationError(
                    User.createDefault(), sMsgs.get("toast_invalid_auth"));

            return;
        }

        // TODO: make distinction between invalid user, user not found, or other non-error state
        //       that should be pulled out of exceptions and handled similarly to above
         // attempt API call:
         // - if API call succeeds, performs callback that updates LiveData output
         // - if fails, set general error and set empty User
        //try {
            mRemoteRepo.register(user, sResponseCallback);
        //}
        //catch (Exception ex) {
            //if (!sUserData.isInitialized()) {
            //    sUserData.setValue(User.createDefault());
            //}

            //if (!sMsgData.isInitialized()) {
            //    sMsgData.setValue(sMsgs.get("toast_unknown_error"));
            //}
        //}
    }

    public void login(@NonNull User user) {
        // local input validation - if fails, output error and return empty user
        //if (!isUsername(user.username) || !isPassword(user.password)) {
        if (user.username.isEmpty() || user.password.isEmpty()) {
            sResponseCallback.onValidationError(
                    User.createDefault(), sMsgs.get("toast_invalid_auth"));

            return;
        }

        // TODO: make distinction between invalid user, user not found, or other non-error state
        //       that should be pulled out of exceptions and handled similarly to above
        // attempt API call:
        // - if API call succeeds, performs callback that updates LiveData output
        // - if fails, set general error and set empty User
        //try {
            // API repo register call creates a user if possible and returns
            mRemoteRepo.login(user, sResponseCallback);
        //}
        //catch (Exception ex) {
        //    if (!sUserData.isInitialized()) {
        //        sUserData.setValue(User.createDefault());
        //    }

        //    if (!sMsgData.isInitialized()) {
        //        sMsgData.setValue(sMsgs.get("toast_unknown_error"));
        //    }
        //}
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
                    "toast_unknown_error", "Unknown error"
            );
        }

        public String get(String key) {
            return mMessages.get(key);
        }
    }
}
