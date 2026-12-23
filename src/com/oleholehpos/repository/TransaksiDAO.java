package com.oleholehpos.repository;

import com.oleholehpos.config.DatabaseConnection;
import com.oleholehpos.model.Transaksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransaksiDAO {

    private static final String BASE_SELECT =
            "SELECT t.id_transaksi, t.kode_transaksi, t.tanggal_transaksi, " +
            "t.id_user, u.nama_lengkap AS nama_kasir, " +
            "t.id_pelanggan, p.nama_pelanggan, " +
            "t.subtotal_harga, t.diskon, t.total_harga, " +
            "t.metode_pembayaran, t.nominal_bayar, t.kembalian " +
            "FROM transaksi t " +
            "JOIN users u ON t.id_user = u.id_user " +
            "LEFT JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan ";

    public int insert(Connection conn, Transaksi trx) throws SQLException {
        String sql = "INSERT INTO transaksi (kode_transaksi, tanggal_transaksi, id_user, id_pelanggan, " +
                     "subtotal_harga, diskon, total_harga, metode_pembayaran, nominal_bayar, kembalian) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, trx.getKodeTransaksi());
            ps.setTimestamp(2, Timestamp.valueOf(trx.getTanggalTransaksi()));
            ps.setInt(3, trx.getIdUser());
            if (trx.getIdPelanggan() != null) {
                ps.setInt(4, trx.getIdPelanggan());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setDouble(5, trx.getSubtotalHarga());
            ps.setDouble(6, trx.getDiskon());
            ps.setDouble(7, trx.getTotalHarga());
            ps.setString(8, trx.getMetodePembayaran());
            ps.setDouble(9, trx.getNominalBayar());
            ps.setDouble(10, trx.getKembalian());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal mendapatkan ID transaksi baru.");
    }

    public List<Transaksi> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY t.tanggal_transaksi DESC";
        List<Transaksi> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Transaksi> findByPeriode(LocalDate mulai, LocalDate akhir) throws SQLException {
        String sql = BASE_SELECT +
                     "WHERE DATE(t.tanggal_transaksi) BETWEEN ? AND ? " +
                     "ORDER BY t.tanggal_transaksi DESC";
        List<Transaksi> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(mulai));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Map<String, Object> getRingkasanHariIni(Integer idUser) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) AS jumlah_transaksi, COALESCE(SUM(total_harga), 0) AS total_omzet " +
                "FROM transaksi WHERE DATE(tanggal_transaksi) = CURDATE()");
        if (idUser != null) {
            sql.append(" AND id_user = ?");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("jumlahTransaksi", 0);
        result.put("totalOmzet", 0.0);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (idUser != null) {
                ps.setInt(1, idUser);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    result.put("jumlahTransaksi", rs.getInt("jumlah_transaksi"));
                    result.put("totalOmzet", rs.getDouble("total_omzet"));
                }
            }
        }
        return result;
    }

    private Transaksi mapRow(ResultSet rs) throws SQLException {
        Transaksi trx = new Transaksi();
        trx.setIdTransaksi(rs.getInt("id_transaksi"));
        trx.setKodeTransaksi(rs.getString("kode_transaksi"));
        Timestamp ts = rs.getTimestamp("tanggal_transaksi");
        if (ts != null) {
            trx.setTanggalTransaksi(ts.toLocalDateTime());
        }
        trx.setIdUser(rs.getInt("id_user"));
        trx.setNamaKasir(rs.getString("nama_kasir"));

        int idPel = rs.getInt("id_pelanggan");
        if (!rs.wasNull()) {
            trx.setIdPelanggan(idPel);
            trx.setNamaPelanggan(rs.getString("nama_pelanggan"));
        } else {
            trx.setNamaPelanggan("Pelanggan Umum");
        }

        trx.setSubtotalHarga(rs.getDouble("subtotal_harga"));
        trx.setDiskon(rs.getDouble("diskon"));
        trx.setTotalHarga(rs.getDouble("total_harga"));
        trx.setMetodePembayaran(rs.getString("metode_pembayaran"));
        trx.setNominalBayar(rs.getDouble("nominal_bayar"));
        trx.setKembalian(rs.getDouble("kembalian"));
        return trx;
    }
}