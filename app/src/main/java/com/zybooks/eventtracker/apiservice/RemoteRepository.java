package com.zybooks.eventtracker.apiservice;

import androidx.annotation.NonNull;

import com.zybooks.eventtracker.backgroundservice.MessageMap;
import com.zybooks.eventtracker.clientmodel.User;

import java.util.Map;

class RemoteRepository {
    // mJWTStore: the JWT encryption/decryption and storage
    protected final EncryptedJWTStore mJWTStore;

    // sMsgs: possible messages for the view
    protected static Messages sMsgs;

    // mMsg: error/status message
    //protected String mMsg;

    // mUser: the user
    //protected User mUser;

    public RemoteRepository(@NonNull EncryptedJWTStore encryptedJWTStore) {
        if (sMsgs == null) {
            sMsgs = new Messages();
        }

        mJWTStore = encryptedJWTStore;
        //mMsg = "";
    }

    //public String message() {
    //    return mMsg;
    //}

    protected String buildErrorMessage (@NonNull String clientMsg, @NonNull String serverMsg) {
        String msg = "Client response: " + clientMsg + "; ";
        return msg + "Server response: " + serverMsg;
    }

    // Messages: stores a map of name keys and non-UI string text values
    protected static class Messages implements MessageMap {
        private final Map<String, String> mMessages;

        public Messages() {
            this.mMessages = Map.of(
                    "toast_user_response_bad_req", "user response not in 200…300 range",
                    "toast_user_response_no_body", "user response body is missing",
                    "toast_user_response_no_user", "missing or invalid user",
                    "toast_user_response_no_msg", "no message found",
                    "toast_user_response_bad_token", "user response token invalid/missing",
                    "toast_user_response_bad_net", "network error",
                    "toast_user_response_unknown", "could not determine server status"
            );
        }

        public String get(String key) {
            return mMessages.get(key);
        }
    }
}
