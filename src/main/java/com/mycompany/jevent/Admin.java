package com.mycompany.jevent;

/**
 * Akun admin.
 * ENCAPSULATION: username dan password dibuat private final dan password TIDAK punya getter,
 * jadi tidak ada cara membaca password dari luar. Pengecekan login dilakukan di dalam
 * class ini lewat verifikasi().
 */
public class Admin {
    private final String username;
    private final String password;

    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
    }

    /**
     * Mencocokkan input login dengan akun ini.
     *
     * @param usernameInput username yang diketik
     * @param passwordInput password yang diketik
     * @return true kalau username dan password sama persis
     */
    public boolean verifikasi(String usernameInput, String passwordInput) {
        return username.equals(usernameInput) && password.equals(passwordInput);
    }

    public String getUsername() {
        return username;
    }
}
