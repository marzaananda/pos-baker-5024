package com.oleholehpos.service;

import com.oleholehpos.model.Kategori;
import com.oleholehpos.repository.KategoriDAO;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class KategoriService {
    private final KategoriDAO kategoriDAO = new KategoriDAO();

    public List<Kategori> getAll() throws SQLException {
        return kategoriDAO.findAll();
    }

    public boolean simpan(Kategori kategori) throws Exception {
        validasi(kategori);
        try {
            return kategoriDAO.insert(kategori);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Nama kategori '" + kategori.getNamaKategori() + "' sudah ada.");
        }
    }

    public boolean ubah(Kategori kategori) throws Exception {
        validasi(kategori);
        try {
            return kategoriDAO.update(kategori);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Nama kategori '" + kategori.getNamaKategori() + "' sudah digunakan.");
        }
    }

    public boolean hapus(int idKategori) throws Exception {
        try {
            return kategoriDAO.delete(idKategori);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Kategori tidak dapat dihapus karena masih digunakan oleh data produk.");
        }
    }

    private void validasi(Kategori kategori) {
        if (kategori.getNamaKategori() == null || kategori.getNamaKategori().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kategori wajib diisi.");
        }
        kategori.setNamaKategori(kategori.getNamaKategori().trim());
    }
}