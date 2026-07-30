package org.example.model;

public class Doktor {

    private int id;
    private String adSoyad;
    private String brans;
    private String hastaneAdi;
    private boolean aktif; // YENİ

    public Doktor(int id, String adSoyad, String brans, String hastaneAdi, boolean aktif) {
        this.id = id;
        this.adSoyad = adSoyad;
        this.brans = brans;
        this.hastaneAdi = hastaneAdi;
        this.aktif = aktif;
    }

    public int getId() {
        return id;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getBrans() {
        return brans;
    }

    public String getHastaneAdi() {
        return hastaneAdi;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
