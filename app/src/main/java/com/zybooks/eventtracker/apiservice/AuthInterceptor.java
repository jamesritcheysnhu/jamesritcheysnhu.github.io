package com.zybooks.eventtracker.apiservice;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.security.GeneralSecurityException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

// AuthInterceptor: all requests requiring authentication sent here
// https://gist.github.com/CreatorB/2a4fc4c92bf93d99b81aa19276ef44ac
public class AuthInterceptor implements Interceptor {

    //private final String mAuthToken;

    //public AuthInterceptor(String token) {
    //    this.mAuthToken = token;
    //}

    private final EncryptedJWTStore mJWTStore;

    public AuthInterceptor (@NonNull EncryptedJWTStore jwtStore) {
        this.mJWTStore = jwtStore;
    }

    @NonNull
    @Override
    public Response intercept(Chain chain) throws IOException {
        // get the decrypted token string
        String decryptedToken = "";

        try {
            decryptedToken = mJWTStore.decryptToken();
        } catch (GeneralSecurityException e) {
            throw new IOException("Cannot access token", e);
        }

        // build the header with the token
        Request original = chain.request();

        Request.Builder builder = original.newBuilder()
                .header("Authorization", decryptedToken);

        Request request = builder.build();
        return chain.proceed(request);
    }
}
