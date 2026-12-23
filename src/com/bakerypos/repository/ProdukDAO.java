package com.bakerypos.repository;

import com.bakerypos.config.DatabaseConnection;
import com.bakerypos.model.Produk;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO implements BaseDAO<Produk> {

    private static final String BASE_SELECT =
            "SELECT p.id_produk, p.kode_produk, p.id_kategori, k.nama_kategori, " +
            "p.nama_produk, p.harga, p.stok, p.satuan, p.tanggal_kedaluwarsa " +
            "FROM produk p JOIN kategori k ON p.id_kategori = k.id_kategori ";

    @Override
    public boolean insert(Produk data) throws SQLException {
        String sql = "INSERT INTO produk (kode_produk, id_kategori, nama_produk, harga, stok, satuan, tanggal_kedaluwarsa) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getKodeProduk());
            ps.setInt(2, data.getIdKategori());
            ps.setString(3, data.getNamaProduk());
            ps.setDouble(4, data.getHarga());
            ps.setInt(5, data.getStok());
            ps.setString(6, data.getSatuan());
            if (data.getTanggalKedaluwarsa() != null) {
                ps.setDate(7, Date.valueOf(data.getTanggalKedaluwarsa()));
            } else {
                ps.setNull(7, Types.DATE);
            }
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Produk data) throws SQLException {
        String sql = "UPDATE produk SET kode_produk = ?, id_kategori = ?, nama_produk = ?, " +
                     "harga = ?, stok = ?, satuan = ?, tanggal_kedaluwarsa = ? WHERE id_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getKodeProduk());
            ps.setInt(2, data.getIdKategori());
            ps.setString(3, data.getNamaProduk());
            ps.setDouble(4, data.getHarga());
            ps.setInt(5, data.getStok());
            ps.setString(6, data.getSatuan());
            if (data.getTanggalKedaluwarsa() != null) {
                ps.setDate(7, Date.valueOf(data.getTanggalKedaluwarsa()));
            } else {
                ps.setNull(7, Types.DATE);
            }
            ps.setInt(8, data.getIdProduk());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM produk WHERE id_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Produk findById(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.id_produk = ?";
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
    public List<Produk> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY p.nama_produk ASC";
        List<Produk> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Produk> search(String keyword, Integer idKategori) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE (p.nama_produk LIKE ? OR p.kode_produk LIKE ?)");
        if (idKategori != null) {
            sql.append(" AND p.id_kategori = ?");
        }
        sql.append(" ORDER BY p.nama_produk ASC");

        List<Produk> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (idKategori != null) {
                ps.setInt(3, idKategori);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean kurangiStok(Connection conn, int idProduk, int qty) throws SQLException {
        String sql = "UPDATE produk SET stok = stok - ? WHERE id_produk = ? AND stok >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, idProduk);
            ps.setInt(3, qty);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Produk> findStokMenipis(int batas) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.stok <= ? ORDER BY p.stok ASC";
        List<Produk> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Produk> findHampirKedaluwarsa(int hari) throws SQLException {
        String sql = BASE_SELECT +
                     "WHERE p.tanggal_kedaluwarsa IS NOT NULL " +
                     "AND p.tanggal_kedaluwarsa <= DATE_ADD(CURDATE(), INTERVAL ? DAY) " +
                     "ORDER BY p.tanggal_kedaluwarsa ASC";
        List<Produk> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hari);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Produk mapRow(ResultSet rs) throws SQLException {
        Produk p = new Produk();
        p.setIdProduk(rs.getInt("id_produk"));
        p.setKodeProduk(rs.getString("kode_produk"));
        p.setIdKategori(rs.getInt("id_kategori"));
        p.setNamaKategori(rs.getString("nama_kategori"));
        p.setNamaProduk(rs.getString("nama_produk"));
        p.setHarga(rs.getDouble("harga"));
        p.setStok(rs.getInt("stok"));
        p.setSatuan(rs.getString("satuan"));
        Date tgl = rs.getDate("tanggal_kedaluwarsa");
        if (tgl != null) {
            p.setTanggalKedaluwarsa(tgl.toLocalDate());
        }
        return p;
    }
}