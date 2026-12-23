package com.oleholehpos.model;

import java.time.LocalDate;

public class Produk {
    private int idProduk;
    private String kodeProduk;
    private int idKategori;
    private String namaKategori;
    private String namaProduk;
    private String pemasok;
    private double harga;
    private int stok;
    private String satuan;
    private LocalDate tanggalKedaluwarsa;

    public Produk() {
    }

    public boolean isStokMenipis(int batas) {
        return this.stok <= batas;
    }

    public boolean isKedaluwarsa() {
        return tanggalKedaluwarsa != null && tanggalKedaluwarsa.isBefore(LocalDate.now());
    }

    public boolean isHampirKedaluwarsa(int hari) {
        if (tanggalKedaluwarsa == null || isKedaluwarsa()) {
            return false;
        }
        return !tanggalKedaluwarsa.isAfter(LocalDate.now().plusDays(hari));
    }

    public String getStatusKedaluwarsa() {
        if (tanggalKedaluwarsa == null)
            return "Non-Expired";
        if (isKedaluwarsa())
            return "Kedaluwarsa";
        if (isHampirKedaluwarsa(14))
            return "Hampir Expired";
        return "Aman";
    }

    public int getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(int idProduk) {
        this.idProduk = idProduk;
    }

    public String getKodeProduk() {
        return kodeProduk;
    }

    public void setKodeProduk(String kodeProduk) {
        this.kodeProduk = kodeProduk;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public String getPemasok() {
        return pemasok;
    }

    public void setPemasok(String pemasok) {
        this.pemasok = pemasok;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga < 0)
            throw new IllegalArgumentException("Harga tidak boleh negatif.");
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0)
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        this.stok = stok;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public LocalDate getTanggalKedaluwarsa() {
        return tanggalKedaluwarsa;
    }

    public void setTanggalKedaluwarsa(LocalDate tanggalKedaluwarsa) {
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }
}