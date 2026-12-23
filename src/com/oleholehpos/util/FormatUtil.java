package com.oleholehpos.util;

import com.oleholehpos.model.DetailTransaksi;
import com.oleholehpos.model.Transaksi;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

public class FormatUtil {
    private static final Locale LOCALE_ID = new Locale("id", "ID");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final DateTimeFormatter KODE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private FormatUtil() {
    }

    public static String formatRupiah(double nominal) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_ID);
        nf.setMaximumFractionDigits(0);
        return nf.format(nominal);
    }

    public static String formatTanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(DATE_FORMAT);
    }

    public static String formatTanggalWaktu(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(DATETIME_FORMAT);
    }

    public static String generateKodeTransaksi() {
        String tgl = LocalDate.now().format(KODE_DATE_FORMAT);
        int acak = 1000 + new Random().nextInt(9000);
        return "TRX-" + tgl + "-" + acak;
    }

    public static String buatTeksStruk(Transaksi trx) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("           TOKO OLEH-OLEH POS           \n");
        sb.append("========================================\n");
        sb.append("No. Nota  : ").append(trx.getKodeTransaksi()).append("\n");
        sb.append("Tanggal   : ").append(formatTanggalWaktu(trx.getTanggalTransaksi())).append("\n");
        sb.append("Kasir     : ").append(trx.getNamaKasir() != null ? trx.getNamaKasir() : "-").append("\n");
        sb.append("Pelanggan : ").append(trx.getNamaPelanggan() != null ? trx.getNamaPelanggan() : "Pelanggan Umum").append("\n");
        sb.append("----------------------------------------\n");

        for (DetailTransaksi item : trx.getItems()) {
            sb.append(item.getNamaProduk()).append("\n");
            sb.append(String.format("  %d x %-15s %14s\n",
                    item.getJumlah(),
                    formatRupiah(item.getHargaSatuan()),
                    formatRupiah(item.getSubtotal())));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Subtotal   : %26s\n", formatRupiah(trx.getSubtotalHarga())));
        if (trx.getDiskon() > 0) {
            sb.append(String.format("Diskon     : %26s\n", "-" + formatRupiah(trx.getDiskon())));
        }
        sb.append(String.format("Total      : %26s\n", formatRupiah(trx.getTotalHarga())));
        sb.append(String.format("Metode     : %26s\n", trx.getMetodePembayaran()));
        sb.append(String.format("Bayar      : %26s\n", formatRupiah(trx.getNominalBayar())));
        sb.append(String.format("Kembalian  : %26s\n", formatRupiah(trx.getKembalian())));
        sb.append("========================================\n");
        sb.append("     Terima Kasih Atas Kunjungan Anda   \n");
        sb.append("========================================\n");
        return sb.toString();
    }
}