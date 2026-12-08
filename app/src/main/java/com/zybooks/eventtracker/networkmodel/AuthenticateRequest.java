package com.zybooks.eventtracker.networkmodel;

// AuthenticateRequest: stores a PLAINTEXT username and password to send to the server API
public class AuthenticateRequest {
    public String username;
    public String password;

    public AuthenticateRequest (String username, String password) {
        this.username = username;
        this.password = password;
    }
}
