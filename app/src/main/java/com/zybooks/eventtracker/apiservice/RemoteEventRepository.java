package com.zybooks.eventtracker.apiservice;

import androidx.annotation.NonNull;

import com.zybooks.eventtracker.backgroundservice.MessageMap;
import com.zybooks.eventtracker.clientmodel.User;

import java.util.Map;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.moshi.MoshiConverterFactory;

public class RemoteEventRepository extends RemoteRepository {
    // mEventApi: the JSON API
    private final EventApi mEventApi;

    public RemoteEventRepository(@NonNull EncryptedJWTStore encryptedJWTStore) {
        super(encryptedJWTStore);

        // TODO: base url routes to localhost in dev, switch to network url in production
        // listen on localhost on port 3000
        // interceptors:
        // https://www.makrosites.com/android-development/retrofit-rest-api-jwt-android/
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(encryptedJWTStore))
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/events/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build();

        mEventApi = retrofit.create(EventApi.class);
    }

    // Messages: stores a map of name keys and non-UI string text values
    private static class Messages implements MessageMap {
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
