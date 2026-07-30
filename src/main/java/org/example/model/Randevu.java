package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Randevu {
    private int id;
    private int hastaId;
    private int doktorId;
    private LocalDateTime tarihSaat;
    private RandevuDurum durum;

    public Randevu(int id, int hastaId, int doktorId, LocalDateTime tarihSaat, RandevuDurum durum) {
        this.id = id;
        this.hastaId = hastaId;
        this.doktorId = doktorId;
        this.tarihSaat = tarihSaat;
        this.durum = durum;
    }

    public int getId() {
        return id;
    }

    public int getHastaId() {
        return hastaId;
    }

    public int getDoktorId() {
        return doktorId;
    }

    public LocalDateTime getTarihSaat() {
        return tarihSaat;
    }

    public RandevuDurum getDurum() {
        return durum;
    }

    public void setDoktorId(int doktorId) {
        this.doktorId = doktorId;
    }

    public void setTarihSaat(LocalDateTime tarihSaat) {
        this.tarihSaat = tarihSaat;
    }

    public void setDurum(RandevuDurum durum) {
        this.durum = durum;
    }

    @Override
    public String toString() {
        return "Randevu{" +
                "id=" + id +
                ", hastaId=" + hastaId +
                ", doktorId=" + doktorId +
                ", tarihSaat=" + tarihSaat +
                ", durum=" + durum +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Randevu)) return false;
        Randevu randevu = (Randevu) o;
        return id == randevu.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
