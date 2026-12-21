package com.bakerypos.model;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Transaksi {
    private int idTransaksi;
    private String kodeTransaksi;
    private LocalDateTime tanggalTransaksi;
    private int idUser;
    private String namaKasir;
    private Integer idPelanggan;
    private String namaPelanggan;
    private double subtotalHarga;
    private double diskon;
    private double totalHarga;
    private String metodePembayaran;
    private double nominalBayar;
    private double kembalian;
    private List<DetailTransaksi> items = new ArrayList<>();

    public Transaksi() {
        this.tanggalTransaksi = LocalDateTime.now();
        this.metodePembayaran = "TUNAI";
    }

    public void hitungTotal() {
        double sub = 0;
        for (DetailTransaksi item : items) {
            item.hitungSubtotal();
            sub += item.getSubtotal();
        }
        this.subtotalHarga = sub;
        this.totalHarga = Math.max(0, this.subtotalHarga - this.diskon);
        this.kembalian = Math.max(0, this.nominalBayar - this.totalHarga);
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public void setKodeTransaksi(String kodeTransaksi) {
        this.kodeTransaksi = kodeTransaksi;
    }

    public LocalDateTime getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public void setTanggalTransaksi(LocalDateTime tanggalTransaksi) {
        this.tanggalTransaksi = tanggalTransaksi;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public void setNamaKasir(String namaKasir) {
        this.namaKasir = namaKasir;
    }

    public Integer getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(Integer idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public double getSubtotalHarga() {
        return subtotalHarga;
    }

    public void setSubtotalHarga(double subtotalHarga) {
        this.subtotalHarga = subtotalHarga;
    }

    public double getDiskon() {
        return diskon;
    }

    public void setDiskon(double diskon) {
        this.diskon = diskon;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public double getNominalBayar() {
        return nominalBayar;
    }

    public void setNominalBayar(double nominalBayar) {
        this.nominalBayar = nominalBayar;
    }

    public double getKembalian() {
        return kembalian;
    }

    public void setKembalian(double kembalian) {
        this.kembalian = kembalian;
    }

    public List<DetailTransaksi> getItems() {
        return items;
    }

    public void setItems(List<DetailTransaksi> items) {
        this.items = items;
    }
}
