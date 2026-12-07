package com.mycompany.jevent.model;
/** Menyimpan akun admin dan memeriksa kecocokan username serta password. */
public class Admin {
    private final String username;
    private final String password;

    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public boolean verifikasi(String usernameInput, String passwordInput) {
        return username.equals(usernameInput) && password.equals(passwordInput);
    }

    public String getUsername() {
        return username;
    }
}
