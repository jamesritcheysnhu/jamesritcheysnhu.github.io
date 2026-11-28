package com.zybooks.eventtracker.apiservice;

import android.content.SharedPreferences;
import android.util.Base64;

import androidx.annotation.NonNull;

import com.zybooks.eventtracker.backgroundservice.EncryptedDataStore;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

/**
 * EncryptedJWTStore:
 * encrypts and decrypts JWT from SharedPreferences
 * Tink AEAD uses Android Keystore to store the encryption keys
 */
public class EncryptedJWTStore {
    private static EncryptedJWTStore sInstance;
    private static EncryptedDataStore sEncryptedDataStore = null;
    private final SharedPreferences mSharedPreferences;

    private EncryptedJWTStore (SharedPreferences sharedPreferences) {
        sInstance = null;
        mSharedPreferences = sharedPreferences;

        if (sEncryptedDataStore == null) {
            sEncryptedDataStore = new EncryptedDataStore(sharedPreferences);
        }
    }

    static EncryptedJWTStore getInstance (SharedPreferences sharedPreferences) {
        if (sInstance == null) {
            sInstance = new EncryptedJWTStore(sharedPreferences);
        }

        return sInstance;
    }

    public void encryptToken(@NonNull String token, @NonNull String username)
            throws GeneralSecurityException, IllegalArgumentException
    {
        if (token.isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }

        if (username.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }

        // non-encrypted data that associates user with token
        byte[] associatedData = createAssociatedData(username).getBytes(StandardCharsets.UTF_8);

        // convert the plaintext token string to a byte array
        byte[] plaintext = token.getBytes(StandardCharsets.UTF_8);

        // encrypt the token
        byte[] ciphertext = sEncryptedDataStore.aead.encrypt(plaintext, associatedData);

        // convert ciphertext byte string to a normal string
        String encryptedToken = base64Encode(ciphertext);

        // store encrypted token local keystore
        String storedToken = createToken(encryptedToken, username);

        mSharedPreferences.edit().putString("encrypted_jwt", storedToken).apply();
    }


    //private String decryptToken(String token, String username)
    public String decryptToken() throws GeneralSecurityException, IllegalArgumentException {
        // get encrypted token from shared preferences
        String rawToken = mSharedPreferences.getString("encrypted_jwt", "");
        String token = getTokenFromRaw(rawToken);
        String username = getUsernameFromRaw(rawToken);

        if (token.isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }

        if (username.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }

        // non-encrypted data that associates user with token
        byte[] associatedData = createAssociatedData(username).getBytes(StandardCharsets.UTF_8);

        // decode the encrypted token to a byte array
        byte[] ciphertext = base64Decode(token);

        // decrypt the token using the encryption key stored in the encrypted data store
        byte[] plaintext = sEncryptedDataStore.aead.decrypt(ciphertext, associatedData);

        // convert plaintext byte string to a normal string
        return new String(plaintext, StandardCharsets.UTF_8);
    }

    private static String base64Encode(final byte[] input) {
        return Base64.encodeToString(input, Base64.DEFAULT);
    }

    private static byte[] base64Decode(String input) {
        return Base64.decode(input, Base64.DEFAULT);
    }

    /**
     * getUsername:
     * - returns username by breaking username:token in two, or throw exception if unable to extract
     */
    private static String getUsernameFromRaw(@NonNull String token) {
        int usernameEndIndex = token.indexOf(':');

        if (usernameEndIndex == -1) {
            String errMsg = "invalid token - must take form of 'username:token'";

            throw new IndexOutOfBoundsException(errMsg);
        }

        return token.substring(0, usernameEndIndex);
    }

    /**
     * createAssociatedData:
     * - returns username:symbol associated data string, or throw exception if username invalid
     */
    private static String createAssociatedData(@NonNull String username) {
        if (username.isEmpty()) {
            String errMsg = "invalid username - length must be greater then zero";

            throw new IllegalArgumentException(errMsg);
        }

        return username + ":auth_jwt";
    }

    /**
     * createToken:
     * - returns username@token string value, or throw exception if token or username invalid
     */
    private static String createToken(@NonNull String token, @NonNull String username) {
        if (token.isEmpty() || username.isEmpty()) {
            String errMsg = "invalid token or username - length must be greater then zero";

            throw new IllegalArgumentException(errMsg);
        }

        return username + ":" + token;
    }

    /**
     * getTokenFromRaw:
     * - returns token by breaking username:token in two, or throw exception if unable to extract it
     */
    private static String getTokenFromRaw(@NonNull String token) {
        int tokenBeginIndex = token.indexOf(':');

        if (tokenBeginIndex == -1) {
            String errMsg = "invalid token - must take form of 'username:token'";

            throw new IndexOutOfBoundsException(errMsg);
        }

        return token.substring(tokenBeginIndex + 1);
    }
}
