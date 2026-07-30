package org.example.store;

import org.example.model.*;

import java.io.*;
import java.time.LocalDateTime;

public class DataStore {


    private static final String DATA_DIR = "data";
    private static final String HASTA_FILE = DATA_DIR + "/hasta.txt";
    private static final String DOKTOR_FILE = DATA_DIR + "/doktor.txt";
    private static final String RANDEVU_FILE = DATA_DIR + "/randevu.txt";


    public static void loadAll(InMemoryStore store) throws IOException {
        new File(DATA_DIR).mkdirs();
        loadHastalar(store);
        loadDoktorlar(store);
        loadRandevular(store);
    }


    private static void loadHastalar(InMemoryStore store) throws IOException {
        File f = new File(HASTA_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;


                String[] p = line.split("\\|");
                if (p.length < 4) continue;

                Hasta h = new Hasta(
                        Integer.parseInt(p[0].trim()),
                        p[1].trim(), // tcKimlik
                        p[2].trim(), // adSoyad
                        p[3].trim()  // telefon
                );
                store.addHasta(h);
            }
        }
    }

    private static void loadDoktorlar(InMemoryStore store) throws IOException {
        File f = new File(DOKTOR_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;


                String[] p = line.split("\\|");
                if (p.length < 5) continue;

                Doktor d = new Doktor(
                        Integer.parseInt(p[0].trim()),
                        p[1].trim(),
                        p[2].trim(),
                        p[3].trim(),
                        Boolean.parseBoolean(p[4].trim())
                );
                store.addDoktor(d);
            }
        }
    }

    private static void loadRandevular(InMemoryStore store) throws IOException {
        File f = new File(RANDEVU_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                // FORMAT: id|hastaId|doktorId|tarihSaat|durum
                String[] p = line.split("\\|");
                if (p.length < 5) continue;

                Randevu r = new Randevu(
                        Integer.parseInt(p[0].trim()),
                        Integer.parseInt(p[1].trim()),
                        Integer.parseInt(p[2].trim()),
                        LocalDateTime.parse(p[3].trim()),
                        RandevuDurum.valueOf(p[4].trim())
                );
                store.addRandevu(r);
            }
        }
    }


    public static void saveAll(InMemoryStore store) throws IOException {
        new File(DATA_DIR).mkdirs();
        saveHastalar(store);
        saveDoktorlar(store);
        saveRandevular(store);
    }

    private static void saveHastalar(InMemoryStore store) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(HASTA_FILE))) {
            for (Hasta h : store.getAllHastalar()) {
                pw.println(
                        h.getId() + "|" +
                                h.getTcKimlik() + "|" +
                                h.getAdSoyad() + "|" +
                                h.getTelefon()
                );
            }
        }
    }

    private static void saveDoktorlar(InMemoryStore store) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DOKTOR_FILE))) {
            for (Doktor d : store.getAllDoktorlar()) {
                pw.println(
                        d.getId() + "|" +
                                d.getAdSoyad() + "|" +
                                d.getBrans() + "|" +
                                d.getHastaneAdi() + "|" +
                                d.isAktif()
                );
            }
        }
    }

    private static void saveRandevular(InMemoryStore store) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(RANDEVU_FILE))) {
            for (Randevu r : store.getAllRandevular()) {
                pw.println(
                        r.getId() + "|" +
                                r.getHastaId() + "|" +
                                r.getDoktorId() + "|" +
                                r.getTarihSaat() + "|" +
                                r.getDurum()
                );
            }
        }
    }
}
