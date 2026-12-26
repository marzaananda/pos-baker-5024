package com.oleholehpos.controller;

import com.oleholehpos.service.AuthService;
import com.oleholehpos.view.LoginFrame;
import com.oleholehpos.view.MainFrame;

import javax.swing.JOptionPane;

public class AuthController {
    private final AuthService authService = new AuthService();

    public void login(LoginFrame loginFrame, String username, String password) {
        try {
            authService.login(username, password);
            loginFrame.dispose();
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    loginFrame,
                    e.getMessage(),
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void logout(MainFrame mainFrame) {
        int konfirmasi = JOptionPane.showConfirmDialog(
                mainFrame,
                "Apakah Anda yakin ingin keluar dari akun ini?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            authService.logout();
            mainFrame.dispose();
            new LoginFrame().setVisible(true);
        }
    }
}