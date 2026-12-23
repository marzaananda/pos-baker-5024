package com.oleholehpos.repository;

import com.oleholehpos.config.DatabaseConnection;
import com.oleholehpos.model.DetailTransaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DetailTransaksiDAO {

    public void insertBatch(Connection conn, int idTransaksi, List<DetailTransaksi> items) throws SQLException {
        String sql = "INSERT INTO detail_transaksi (id_transaksi, id_produk, jumlah, harga_satuan, subtotal) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (DetailTransaksi item : items) {
                ps.setInt(1, idTransaksi);
                ps.setInt(2, item.getIdProduk());
                ps.setInt(3, item.getJumlah());
                ps.setDouble(4, item.getHargaSatuan());
                ps.setDouble(5, item.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<DetailTransaksi> findByTransaksiId(int idTransaksi) throws SQLException {
        String sql = "SELECT d.id_detail, d.id_transaksi, d.id_produk, p.nama_produk, " +
                     "d.jumlah, d.harga_satuan, d.subtotal " +
                     "FROM detail_transaksi d " +
                     "JOIN produk p ON d.id_produk = p.id_produk " +
                     "WHERE d.id_transaksi = ?";
        List<DetailTransaksi> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailTransaksi d = new DetailTransaksi();
                    d.setIdDetail(rs.getInt("id_detail"));
                    d.setIdTransaksi(rs.getInt("id_transaksi"));
                    d.setIdProduk(rs.getInt("id_produk"));
                    d.setNamaProduk(rs.getString("nama_produk"));
                    d.setJumlah(rs.getInt("jumlah"));
                    d.setHargaSatuan(rs.getDouble("harga_satuan"));
                    d.setSubtotal(rs.getDouble("subtotal"));
                    list.add(d);
                }
            }
        }
        return list;
    }
}