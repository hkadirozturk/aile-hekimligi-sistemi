package org.example.model;

import java.util.Objects;

public class Hasta {

    private int id;
    private String tcKimlik; // YENİ (benzersiz)
    private String adSoyad;
    private String telefon;

    public Hasta(int id, String tcKimlik, String adSoyad, String telefon) {
        this.id = id;
        this.tcKimlik = tcKimlik;
        this.adSoyad = adSoyad;
        this.telefon = telefon;
    }

    public int getId() {
        return id;
    }

    public String getTcKimlik() {
        return tcKimlik;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getTelefon() {
        return telefon;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Hasta)) return false;
        Hasta hasta = (Hasta) o;
        return tcKimlik.equals(hasta.tcKimlik);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tcKimlik);
    }
}
