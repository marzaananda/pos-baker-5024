package com.oleholehpos.service;

import com.oleholehpos.model.User;
import com.oleholehpos.repository.UserDAO;
import com.oleholehpos.util.SessionManager;

import java.sql.SQLException;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws Exception {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        }

        try {
            User user = userDAO.findByUsername(username.trim());
            if (user == null || !user.getPassword().equals(password)) {
                throw new IllegalArgumentException("Username atau password salah.");
            }
            if (!user.isStatusAktif()) {
                throw new IllegalStateException("Akun ini sedang dinonaktifkan. Hubungi Admin.");
            }

            SessionManager.setCurrentUser(user);
            return user;
        } catch (SQLException e) {
            throw new Exception("Gagal terhubung ke database saat login: " + e.getMessage(), e);
        }
    }

    public void logout() {
        SessionManager.clear();
    }
}