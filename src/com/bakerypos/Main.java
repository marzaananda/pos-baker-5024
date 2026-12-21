package com.bakerypos;

import com.bakerypos.config.DatabaseConnection;

public class Main {
    public static void main(String[] args) {
        try (var conn = DatabaseConnection.getConnection()) {
            System.out.println("Koneksi MySQL BERHASIL!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
