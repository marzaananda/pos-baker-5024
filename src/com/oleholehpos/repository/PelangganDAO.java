package com.oleholehpos.repository;

import com.oleholehpos.config.DatabaseConnection;
import com.oleholehpos.model.Pelanggan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganDAO implements BaseDAO<Pelanggan> {

    @Override
    public boolean insert(Pelanggan data) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_telepon, alamat) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getNamaPelanggan());
            ps.setString(2, data.getNoTelepon());
            ps.setString(3, data.getAlamat());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Pelanggan data) throws SQLException {
        String sql = "UPDATE pelanggan SET nama_pelanggan = ?, no_telepon = ?, alamat = ? WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getNamaPelanggan());
            ps.setString(2, data.getNoTelepon());
            ps.setString(3, data.getAlamat());
            ps.setInt(4, data.getIdPelanggan());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Pelanggan findById(int id) throws SQLException {
        String sql = "SELECT id_pelanggan, nama_pelanggan, no_telepon, alamat FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Pelanggan> findAll() throws SQLException {
        String sql = "SELECT id_pelanggan, nama_pelanggan, no_telepon, alamat FROM pelanggan ORDER BY nama_pelanggan ASC";
        List<Pelanggan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Pelanggan mapRow(ResultSet rs) throws SQLException {
        return new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("nama_pelanggan"),
                rs.getString("no_telepon"),
                rs.getString("alamat")
        );
    }
}