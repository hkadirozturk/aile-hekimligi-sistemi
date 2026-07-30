//package org.example;
//
//import org.example.model.*;
//import org.example.store.DataStore;
//import org.example.store.InMemoryStore;
//
//import java.time.LocalDateTime;
//import java.time.Month;
//
//public class TestRunner {
//
//    public static void main(String[] args) {
//
//        InMemoryStore store = new InMemoryStore();
//
//        // =========================
//        // DOSYADAN OKU
//        // =========================
//        try {
//            DataStore.loadAll(store);
//            System.out.println("Dosyadan veriler yüklendi");
//        } catch (Exception e) {
//            System.out.println("Dosya okuma hatası: " + e.getMessage());
//        }
//
//        // =========================
//        // HASTALAR (OTO ID)
//        // =========================
//        int h1 = store.generateHastaId();
//        int h2 = store.generateHastaId();
//
//        store.addHasta(new Hasta(h1, "Ali Veli", "5551112233"));
//        store.addHasta(new Hasta(h2, "Ayşe Demir", "5552223344"));
//
//        // =========================
//        // DOKTORLAR (HASTANE BİLGİLİ)
//        // =========================
//        int d1 = store.generateDoktorId();
//        int d2 = store.generateDoktorId();
//        int d3 = store.generateDoktorId();
//
//        store.addDoktor(new Doktor(d1, "Dr. Mehmet Kaya", "Kardiyoloji", "Şehir Hastanesi"));
//        store.addDoktor(new Doktor(d2, "Dr. Elif Yılmaz", "Dahiliye", "Devlet Hastanesi"));
//        store.addDoktor(new Doktor(d3, "Dr. Ahmet Can", "Ortopedi", "Şehir Hastanesi"));
//
//        // =========================
//        // RANDEVULAR
//        // =========================
//        int r1 = store.generateRandevuId();
//        int r2 = store.generateRandevuId();
//        int r3 = store.generateRandevuId();
//
//        store.addRandevu(new Randevu(
//                r1, h1, d1,
//                LocalDateTime.of(2025, Month.JANUARY, 10, 10, 0),
//                RandevuDurum.AKTIF
//        ));
//
//        store.addRandevu(new Randevu(
//                r2, h2, d2,
//                LocalDateTime.of(2025, Month.JANUARY, 11, 11, 0),
//                RandevuDurum.AKTIF
//        ));
//
//        store.addRandevu(new Randevu(
//                r3, h1, d3,
//                LocalDateTime.of(2025, Month.JANUARY, 12, 9, 30),
//                RandevuDurum.AKTIF
//        ));
//
//        System.out.println("\n=== TÜM RANDEVULAR ===");
//        store.getAllRandevular().forEach(System.out::println);
//
//        // =========================
//        // ⭐ AD SOYADA GÖRE FİLTRE TESTİ
//        // =========================
//        System.out.println("\n=== AD SOYADA GÖRE RANDEVU FİLTRE (\"ali\") ===");
//        store.queryRandevularByHastaAdSoyad("ali")
//                .forEach(System.out::println);
//
//        // =========================
//        // DOSYAYA YAZ
//        // =========================
//        try {
//            DataStore.saveAll(store);
//            System.out.println("\nDosyaya veriler kaydedildi");
//        } catch (Exception e) {
//            System.out.println("Dosya yazma hatası: " + e.getMessage());
//        }
//
//        System.out.println("\n=== TEST TAMAMLANDI ===");
//    }
//}
