package com.oleholehpos;

import com.oleholehpos.config.DatabaseConnection;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Koneksi ke database pos_oleholeh BERHASIL!");
                System.out.println("Database aktif: " + conn.getCatalog());
            }
        } catch (Exception e) {
            System.out.println("Koneksi GAGAL:");
            e.printStackTrace();
        }
    }
}