package com.oleholehpos.service;

import com.oleholehpos.model.DetailTransaksi;
import com.oleholehpos.model.Transaksi;
import com.oleholehpos.repository.DetailTransaksiDAO;
import com.oleholehpos.repository.TransaksiDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class LaporanService {
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final DetailTransaksiDAO detailDAO = new DetailTransaksiDAO();

    public List<Transaksi> getRiwayatTransaksi() throws SQLException {
        return transaksiDAO.findAll();
    }

    public List<DetailTransaksi> getDetailTransaksi(int idTransaksi) throws SQLException {
        return detailDAO.findByTransaksiId(idTransaksi);
    }

    public List<Transaksi> getLaporanPeriode(LocalDate mulai, LocalDate akhir) throws Exception {
        if (mulai == null || akhir == null) {
            throw new IllegalArgumentException("Tanggal mulai dan tanggal akhir wajib diisi.");
        }
        if (mulai.isAfter(akhir)) {
            throw new IllegalArgumentException("Tanggal mulai tidak boleh lebih besar dari tanggal akhir.");
        }
        return transaksiDAO.findByPeriode(mulai, akhir);
    }

    public Map<String, Object> getRingkasanHariIni(Integer idUser) throws SQLException {
        return transaksiDAO.getRingkasanHariIni(idUser);
    }
}