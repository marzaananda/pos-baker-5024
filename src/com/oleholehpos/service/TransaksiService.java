package com.oleholehpos.service;

import com.oleholehpos.config.DatabaseConnection;
import com.oleholehpos.model.DetailTransaksi;
import com.oleholehpos.model.Produk;
import com.oleholehpos.model.Transaksi;
import com.oleholehpos.model.User;
import com.oleholehpos.repository.DetailTransaksiDAO;
import com.oleholehpos.repository.ProdukDAO;
import com.oleholehpos.repository.TransaksiDAO;
import com.oleholehpos.util.FormatUtil;
import com.oleholehpos.util.SessionManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class TransaksiService {
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final DetailTransaksiDAO detailDAO = new DetailTransaksiDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();

    public Transaksi prosesTransaksi(Transaksi trx) throws Exception {
        if (trx.getItems() == null || trx.getItems().isEmpty()) {
            throw new IllegalArgumentException("Keranjang belanja masih kosong.");
        }

        // 1. Validasi stok & kedaluwarsa tiap item dari database
        double subtotal = 0;
        for (DetailTransaksi item : trx.getItems()) {
            if (item.getJumlah() <= 0) {
                throw new IllegalArgumentException("Jumlah beli untuk " + item.getNamaProduk() + " harus lebih dari 0.");
            }
            Produk produkDb = produkDAO.findById(item.getIdProduk());
            if (produkDb == null) {
                throw new IllegalStateException("Produk " + item.getNamaProduk() + " tidak ditemukan di database.");
            }
            if (produkDb.isKedaluwarsa()) {
                throw new IllegalStateException("Produk " + produkDb.getNamaProduk() + " sudah kedaluwarsa dan tidak boleh dijual.");
            }
            if (produkDb.getStok() < item.getJumlah()) {
                throw new IllegalStateException("Stok " + produkDb.getNamaProduk() + " tidak mencukupi (tersedia: " + produkDb.getStok() + ").");
            }
            item.setHargaSatuan(produkDb.getHarga());
            item.hitungSubtotal();
            subtotal += item.getSubtotal();
        }

        // 2. Validasi diskon & metode pembayaran
        trx.setSubtotalHarga(subtotal);
        if (trx.getDiskon() < 0 || trx.getDiskon() > subtotal) {
            throw new IllegalArgumentException("Diskon tidak valid (harus antara 0 dan subtotal belanja).");
        }

        double totalHarga = subtotal - trx.getDiskon();
        trx.setTotalHarga(totalHarga);

        if (!"TUNAI".equalsIgnoreCase(trx.getMetodePembayaran())) {
            trx.setNominalBayar(totalHarga);
            trx.setKembalian(0);
        } else {
            if (trx.getNominalBayar() < totalHarga) {
                throw new IllegalArgumentException("Nominal pembayaran kurang dari total belanja.");
            }
            trx.setKembalian(trx.getNominalBayar() - totalHarga);
        }

        // 3. Lengkapi metadata transaksi
        User kasir = SessionManager.getCurrentUser();
        if (kasir == null) {
            throw new IllegalStateException("Sesi login tidak ditemukan. Silakan login ulang.");
        }
        trx.setIdUser(kasir.getIdUser());
        trx.setNamaKasir(kasir.getNamaLengkap());
        trx.setKodeTransaksi(FormatUtil.generateKodeTransaksi());
        trx.setTanggalTransaksi(LocalDateTime.now());

        // 4. Eksekusi Transaksi JDBC Atomik (Commit / Rollback)
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int idTransaksiBaru = transaksiDAO.insert(conn, trx);
            trx.setIdTransaksi(idTransaksiBaru);

            detailDAO.insertBatch(conn, idTransaksiBaru, trx.getItems());

            for (DetailTransaksi item : trx.getItems()) {
                boolean stokBerkurang = produkDAO.kurangiStok(conn, item.getIdProduk(), item.getJumlah());
                if (!stokBerkurang) {
                    throw new SQLException("Gagal mengurangi stok untuk " + item.getNamaProduk() + " (stok tidak mencukupi).");
                }
            }

            conn.commit();
            return trx;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw new Exception("Transaksi dibatalkan: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}