package com.oleholehpos.service;

import com.oleholehpos.model.Pelanggan;
import com.oleholehpos.repository.PelangganDAO;

import java.sql.SQLException;
import java.util.List;

public class PelangganService {
    private final PelangganDAO pelangganDAO = new PelangganDAO();

    public List<Pelanggan> getAll() throws SQLException {
        return pelangganDAO.findAll();
    }

    public boolean simpan(Pelanggan pelanggan) throws Exception {
        validasi(pelanggan);
        return pelangganDAO.insert(pelanggan);
    }

    public boolean ubah(Pelanggan pelanggan) throws Exception {
        validasi(pelanggan);
        return pelangganDAO.update(pelanggan);
    }

    public boolean hapus(int idPelanggan) throws SQLException {
        return pelangganDAO.delete(idPelanggan);
    }

    private void validasi(Pelanggan pelanggan) {
        if (pelanggan.getNamaPelanggan() == null || pelanggan.getNamaPelanggan().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        pelanggan.setNamaPelanggan(pelanggan.getNamaPelanggan().trim());
    }
}