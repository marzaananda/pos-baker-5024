package com.oleholehpos.service;

import com.oleholehpos.model.Produk;
import com.oleholehpos.repository.ProdukDAO;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class ProdukService {
    private final ProdukDAO produkDAO = new ProdukDAO();

    public List<Produk> getAll() throws SQLException {
        return produkDAO.findAll();
    }

    public List<Produk> cariProduk(String keyword, Integer idKategori) throws SQLException {
        return produkDAO.search(keyword, idKategori);
    }

    public List<Produk> getStokMenipis(int batas) throws SQLException {
        return produkDAO.findStokMenipis(batas);
    }

    public List<Produk> getHampirKedaluwarsa(int hari) throws SQLException {
        return produkDAO.findHampirKedaluwarsa(hari);
    }

    public boolean simpan(Produk produk) throws Exception {
        validasi(produk);
        try {
            return produkDAO.insert(produk);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Kode produk '" + produk.getKodeProduk() + "' sudah terdaftar.");
        }
    }

    public boolean ubah(Produk produk) throws Exception {
        validasi(produk);
        try {
            return produkDAO.update(produk);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Kode produk '" + produk.getKodeProduk() + "' sudah digunakan produk lain.");
        }
    }

    public boolean hapus(int idProduk) throws Exception {
        try {
            return produkDAO.delete(idProduk);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Produk tidak dapat dihapus karena sudah tercatat dalam riwayat transaksi.");
        }
    }

    private void validasi(Produk produk) {
        if (produk.getKodeProduk() == null || produk.getKodeProduk().trim().isEmpty()) {
            throw new IllegalArgumentException("Kode produk wajib diisi.");
        }
        if (produk.getNamaProduk() == null || produk.getNamaProduk().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama produk wajib diisi.");
        }
        if (produk.getIdKategori() <= 0) {
            throw new IllegalArgumentException("Kategori produk wajib dipilih.");
        }
        if (produk.getHarga() < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif.");
        }
        if (produk.getStok() < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        if (produk.getSatuan() == null || produk.getSatuan().trim().isEmpty()) {
            produk.setSatuan("pcs");
        }
        if (produk.getPemasok() != null) {
            String pemasokTrim = produk.getPemasok().trim();
            produk.setPemasok(pemasokTrim.isEmpty() ? null : pemasokTrim);
        }

        produk.setKodeProduk(produk.getKodeProduk().trim().toUpperCase());
        produk.setNamaProduk(produk.getNamaProduk().trim());
    }
}