package com.oleholehpos.controller;

import com.oleholehpos.model.Produk;
import com.oleholehpos.model.User;
import com.oleholehpos.service.LaporanService;
import com.oleholehpos.service.ProdukService;
import com.oleholehpos.util.SessionManager;
import com.oleholehpos.view.AdminDashboardPanel;
import com.oleholehpos.view.KasirDashboardPanel;

import javax.swing.JOptionPane;
import java.util.List;
import java.util.Map;

public class DashboardController {
    private final LaporanService laporanService = new LaporanService();
    private final ProdukService produkService = new ProdukService();

    public void muatDashboardAdmin(AdminDashboardPanel view) {
        try {
            Map<String, Object> ringkasan = laporanService.getRingkasanHariIni(null);
            int jumlahTransaksi = (int) ringkasan.get("jumlahTransaksi");
            double totalOmzet = (double) ringkasan.get("totalOmzet");

            List<Produk> stokMenipis = produkService.getStokMenipis(5);
            List<Produk> hampirExpired = produkService.getHampirKedaluwarsa(14);

            view.tampilkanRingkasan(jumlahTransaksi, totalOmzet);
            view.tampilkanStokMenipis(stokMenipis);
            view.tampilkanKedaluwarsa(hampirExpired);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    view,
                    "Gagal memuat dashboard admin: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void muatDashboardKasir(KasirDashboardPanel view) {
        User user = SessionManager.getCurrentUser();
        if (user == null)
            return;

        try {
            Map<String, Object> ringkasan = laporanService.getRingkasanHariIni(user.getIdUser());
            int jumlahTransaksi = (int) ringkasan.get("jumlahTransaksi");
            double totalNilai = (double) ringkasan.get("totalOmzet");

            List<Produk> stokMenipis = produkService.getStokMenipis(5);
            List<Produk> hampirExpired = produkService.getHampirKedaluwarsa(14);

            view.tampilkanRingkasan(jumlahTransaksi, totalNilai);
            view.tampilkanStokMenipis(stokMenipis);
            view.tampilkanKedaluwarsa(hampirExpired);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    view,
                    "Gagal memuat dashboard kasir: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}