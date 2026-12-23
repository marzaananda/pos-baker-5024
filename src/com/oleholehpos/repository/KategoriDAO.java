package com.oleholehpos.repository;

import com.oleholehpos.config.DatabaseConnection;
import com.oleholehpos.model.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriDAO implements BaseDAO<Kategori> {

    @Override
    public boolean insert(Kategori data) throws SQLException {
        String sql = "INSERT INTO kategori (nama_kategori, deskripsi) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getNamaKategori());
            ps.setString(2, data.getDeskripsi());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Kategori data) throws SQLException {
        String sql = "UPDATE kategori SET nama_kategori = ?, deskripsi = ? WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getNamaKategori());
            ps.setString(2, data.getDeskripsi());
            ps.setInt(3, data.getIdKategori());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Kategori findById(int id) throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori, deskripsi FROM kategori WHERE id_kategori = ?";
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
    public List<Kategori> findAll() throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori, deskripsi FROM kategori ORDER BY nama_kategori ASC";
        List<Kategori> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Kategori mapRow(ResultSet rs) throws SQLException {
        return new Kategori(
                rs.getInt("id_kategori"),
                rs.getString("nama_kategori"),
                rs.getString("deskripsi")
        );
    }
}