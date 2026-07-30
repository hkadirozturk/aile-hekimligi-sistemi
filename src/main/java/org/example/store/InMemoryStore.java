package org.example.store;

import org.example.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class InMemoryStore {


    public interface StoreListener {
        void onDataChanged();
    }

    private final List<StoreListener> listeners = new ArrayList<>();

    public void addListener(StoreListener l) {
        if (l != null) listeners.add(l);
    }

    public void removeListener(StoreListener l) {
        listeners.remove(l);
    }

    private void notifyChanged() {
        for (StoreListener l : new ArrayList<>(listeners)) {
            try { l.onDataChanged(); } catch (Exception ignored) {}
        }
    }


    private int nextHastaId = 1;
    private int nextDoktorId = 1;
    private int nextRandevuId = 1;


    private final Map<Integer, Hasta> hastalar = new HashMap<>();
    private final Map<String, Hasta> hastaByTc = new HashMap<>(); // TC benzersiz

    private final Map<Integer, Doktor> doktorlar = new HashMap<>();
    private final Map<Integer, Randevu> randevular = new HashMap<>();


    private final Map<Integer, List<Integer>> randevuIdsByHasta = new HashMap<>();
    private final Map<Integer, List<Integer>> randevuIdsByDoktor = new HashMap<>();


    private final Map<Integer, Set<LocalDateTime>> doluSaatByDoktor = new HashMap<>();


    public int generateHastaId() { return nextHastaId++; }
    public int generateDoktorId() { return nextDoktorId++; }
    public int generateRandevuId() { return nextRandevuId++; }


    public Hasta getHastaByTc(String tc) {
        if (tc == null) return null;
        return hastaByTc.get(tc.trim());
    }

    public void addHasta(Hasta h) {
        if (hastaByTc.containsKey(h.getTcKimlik())) {
            throw new IllegalArgumentException("Aynı TC ile ikinci hasta kaydı yapılamaz!");
        }
        hastalar.put(h.getId(), h);
        hastaByTc.put(h.getTcKimlik(), h);
        nextHastaId = Math.max(nextHastaId, h.getId() + 1);

        notifyChanged();
    }

    public void updateHasta(int hastaId, String yeniTc, String yeniAdSoyad, String yeniTelefon) {
        Hasta eski = hastalar.get(hastaId);
        if (eski == null) throw new IllegalArgumentException("Hasta bulunamadı");

        String tc = (yeniTc == null) ? "" : yeniTc.trim();

        // tc kontrolü
        if (!eski.getTcKimlik().equals(tc) && hastaByTc.containsKey(tc)) {
            throw new IllegalArgumentException("Bu TC zaten kayıtlı");
        }

        // mapleri güncelliyoz
        hastaByTc.remove(eski.getTcKimlik());
        Hasta yeni = new Hasta(hastaId, tc, yeniAdSoyad.trim(), yeniTelefon.trim());
        hastalar.put(hastaId, yeni);
        hastaByTc.put(tc, yeni);

        notifyChanged();
    }

    public Hasta getHasta(int id) {
        return hastalar.get(id);
    }

    public List<Hasta> getAllHastalar() {
        return new ArrayList<>(hastalar.values());
    }

    public void deleteHasta(int hastaId) {
        List<Integer> ids = new ArrayList<>(
                randevuIdsByHasta.getOrDefault(hastaId, Collections.emptyList())
        );
        for (int rid : ids) {
            deleteRandevu(rid);
        }

        Hasta h = hastalar.remove(hastaId);
        if (h != null) {
            hastaByTc.remove(h.getTcKimlik());
        }
        randevuIdsByHasta.remove(hastaId);

        notifyChanged();
    }

    // =========================
    // DOKTOR CRUD
    // =========================
    public void addDoktor(Doktor d) {
        doktorlar.put(d.getId(), d);
        nextDoktorId = Math.max(nextDoktorId, d.getId() + 1);

        notifyChanged();
    }

    public void updateDoktor(int doktorId, String adSoyad, String brans, String hastaneAdi, boolean aktif) {
        Doktor eski = doktorlar.get(doktorId);
        if (eski == null) throw new IllegalArgumentException("Doktor bulunamadı");


        Doktor yeni = new Doktor(doktorId, adSoyad.trim(), brans.trim(), hastaneAdi.trim(), aktif);
        doktorlar.put(doktorId, yeni);

        notifyChanged();
    }

    public void setDoktorAktif(int doktorId, boolean aktif) {
        Doktor d = doktorlar.get(doktorId);
        if (d == null) throw new IllegalArgumentException("Doktor bulunamadı");
        d.setAktif(aktif);

        notifyChanged();
    }

    public boolean isDoktorAktif(int doktorId) {
        Doktor d = doktorlar.get(doktorId);
        return d != null && d.isAktif();
    }

    public Doktor getDoktor(int id) {
        return doktorlar.get(id);
    }

    public List<Doktor> getAllDoktorlar() {
        return new ArrayList<>(doktorlar.values());
    }

    public void deleteDoktor(int doktorId) {
        List<Integer> ids = new ArrayList<>(
                randevuIdsByDoktor.getOrDefault(doktorId, Collections.emptyList())
        );
        for (int rid : ids) {
            deleteRandevu(rid);
        }

        doktorlar.remove(doktorId);
        randevuIdsByDoktor.remove(doktorId);
        doluSaatByDoktor.remove(doktorId);

        notifyChanged();
    }
    //randevu ekleme
    public void addRandevu(Randevu r) {

        Doktor doktor = doktorlar.get(r.getDoktorId());
        if (doktor == null || !doktor.isAktif()) {
            throw new IllegalArgumentException("Doktor aktif değil (izinli)");
        }

        // AYNI GÜN AYNI DOKTORA 2. RANDEVU ENGELİ
        List<Integer> hastaRandevulari =
                randevuIdsByHasta.getOrDefault(r.getHastaId(), Collections.emptyList());

        for (Integer rid : hastaRandevulari) {
            Randevu eski = randevular.get(rid);
            if (eski == null) continue;

            if (eski.getDoktorId() == r.getDoktorId()
                    && eski.getDurum() == RandevuDurum.AKTIF
                    && eski.getTarihSaat().toLocalDate().equals(r.getTarihSaat().toLocalDate())) {

                throw new IllegalArgumentException("Aynı doktora aynı gün ikinci randevu alınamaz!");
            }
        }

        // SAAT ÇAKIŞMASI
        doluSaatByDoktor.putIfAbsent(r.getDoktorId(), new HashSet<>());
        if (doluSaatByDoktor.get(r.getDoktorId()).contains(r.getTarihSaat())) {
            throw new IllegalArgumentException("Doktor bu saatte dolu!");
        }
        doluSaatByDoktor.get(r.getDoktorId()).add(r.getTarihSaat());

        randevular.put(r.getId(), r);

        randevuIdsByHasta.putIfAbsent(r.getHastaId(), new ArrayList<>());
        randevuIdsByDoktor.putIfAbsent(r.getDoktorId(), new ArrayList<>());

        randevuIdsByHasta.get(r.getHastaId()).add(r.getId());
        randevuIdsByDoktor.get(r.getDoktorId()).add(r.getId());

        nextRandevuId = Math.max(nextRandevuId, r.getId() + 1);

        notifyChanged();
    }

    public int createRandevuAktif(int hastaId, int doktorId, LocalDateTime tarihSaat) {
        int rid = generateRandevuId();
        Randevu r = new Randevu(
                rid,
                hastaId,
                doktorId,
                tarihSaat,
                RandevuDurum.AKTIF
        );
        addRandevu(r);
        return rid;
    }

    public Randevu getRandevu(int id) {
        return randevular.get(id);
    }

    public List<Randevu> getAllRandevular() {
        return new ArrayList<>(randevular.values());
    }

    public void cancelRandevu(int id) {
        Randevu r = randevular.get(id);
        if (r == null || r.getDurum() == RandevuDurum.IPTAL) return;

        doluSaatByDoktor.getOrDefault(r.getDoktorId(), Collections.emptySet()).remove(r.getTarihSaat());
        r.setDurum(RandevuDurum.IPTAL);

        notifyChanged();
    }


    public void deleteIptalRandevu(int id) {
        Randevu r = randevular.get(id);
        if (r == null) return;
        if (r.getDurum() != RandevuDurum.IPTAL) {
            throw new IllegalArgumentException("Sadece IPTAL randevu silinebilir");
        }
        deleteRandevu(id);
    }

    public void deleteRandevu(int id) {
        Randevu r = randevular.remove(id);
        if (r == null) return;

        if (r.getDurum() == RandevuDurum.AKTIF) {
            doluSaatByDoktor.getOrDefault(r.getDoktorId(), Collections.emptySet()).remove(r.getTarihSaat());
        }

        randevuIdsByHasta.getOrDefault(r.getHastaId(), new ArrayList<>()).remove(Integer.valueOf(id));
        randevuIdsByDoktor.getOrDefault(r.getDoktorId(), new ArrayList<>()).remove(Integer.valueOf(id));

        notifyChanged();
    }

    // Randevu update etme kısmı
    public void updateRandevuSaat(int randevuId, LocalDateTime yeniTarihSaat) {
        Randevu eski = randevular.get(randevuId);
        if (eski == null) throw new IllegalArgumentException("Randevu bulunamadı");
        if (eski.getDurum() == RandevuDurum.IPTAL) throw new IllegalArgumentException("İptal randevu güncellenemez");
        if (yeniTarihSaat == null) {
            throw new IllegalArgumentException("Yeni tarih/saat boş olamaz");
        }
        if (yeniTarihSaat.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Geçmiş saate randevu güncellenemez");
        }


        Doktor doktor = doktorlar.get(eski.getDoktorId());
        if (doktor == null || !doktor.isAktif()) throw new IllegalArgumentException("Doktor aktif değil (izinli)");

        int doktorId = eski.getDoktorId();

        //  eski saati bosaltma
        doluSaatByDoktor.getOrDefault(doktorId, Collections.emptySet()).remove(eski.getTarihSaat());

        //  yeni saat dolu mu
        doluSaatByDoktor.putIfAbsent(doktorId, new HashSet<>());
        Set<LocalDateTime> dolular = doluSaatByDoktor.get(doktorId);
        if (dolular.contains(yeniTarihSaat)) {
            dolular.add(eski.getTarihSaat());
            throw new IllegalArgumentException("Doktor bu saatte dolu!");
        }

        //  aynı gün aynı doktora ikinci randevu alınmama kısmı
        List<Integer> hastaRandevulari =
                randevuIdsByHasta.getOrDefault(eski.getHastaId(), Collections.emptyList());

        for (Integer rid : hastaRandevulari) {
            if (rid == randevuId) continue;
            Randevu diger = randevular.get(rid);
            if (diger == null) continue;

            if (diger.getDoktorId() == doktorId
                    && diger.getDurum() == RandevuDurum.AKTIF
                    && diger.getTarihSaat().toLocalDate().equals(yeniTarihSaat.toLocalDate())) {


                dolular.add(eski.getTarihSaat());
                throw new IllegalArgumentException("Aynı doktora aynı gün ikinci randevu alınamaz!");
            }
        }


        dolular.add(yeniTarihSaat);

        Randevu yeni = new Randevu(
                eski.getId(),
                eski.getHastaId(),
                eski.getDoktorId(),
                yeniTarihSaat,
                eski.getDurum()
        );
        randevular.put(randevuId, yeni);

        notifyChanged();
    }


    // AD-SOYAD FİLTER

    public List<Hasta> findHastalarByAdSoyad(String adParca) {
        String q = (adParca == null ? "" : adParca).toLowerCase();
        List<Hasta> out = new ArrayList<>();

        for (Hasta h : hastalar.values()) {
            if (h.getAdSoyad().toLowerCase().contains(q)) {
                out.add(h);
            }
        }
        return out;
    }

    public List<Randevu> queryRandevularByHastaAdSoyad(String adParca) {
        List<Randevu> out = new ArrayList<>();
        for (Hasta h : findHastalarByAdSoyad(adParca)) {
            out.addAll(queryRandevularByHastaId(h.getId()));
        }
        out.sort(Comparator.comparing(Randevu::getTarihSaat));
        return out;
    }

    public List<Randevu> queryRandevularByHastaId(int hastaId) {
        List<Randevu> out = new ArrayList<>();
        for (Integer id : randevuIdsByHasta.getOrDefault(hastaId, Collections.emptyList())) {
            Randevu r = randevular.get(id);
            if (r != null) out.add(r);
        }
        return out;
    }


    //  Tüm randevular: doktor adına göre sırala
    public List<Randevu> getAllRandevularSortedByDoktorAd() {
        List<Randevu> list = getAllRandevular();
        list.sort((a, b) -> {
            Doktor da = getDoktor(a.getDoktorId());
            Doktor db = getDoktor(b.getDoktorId());
            String na = da == null ? "" : da.getAdSoyad();
            String nb = db == null ? "" : db.getAdSoyad();
            int c = na.compareToIgnoreCase(nb);
            if (c != 0) return c;
            return a.getTarihSaat().compareTo(b.getTarihSaat());
        });
        return list;
    }

    // =========================
    // HASTANE / BRANŞ / DOKTOR
    // =========================
    public Set<String> getHastaneAdlari() {
        Set<String> set = new TreeSet<>();
        for (Doktor d : doktorlar.values()) {
            set.add(d.getHastaneAdi());
        }
        return set;
    }

    public Set<String> getBranslarByHastane(String hastane) {
        Set<String> set = new TreeSet<>();
        for (Doktor d : doktorlar.values()) {
            if (d.getHastaneAdi().equals(hastane)) {
                set.add(d.getBrans());
            }
        }
        return set;
    }

    public List<Doktor> getDoktorlarByHastaneBrans(String hastane, String brans) {
        List<Doktor> out = new ArrayList<>();
        for (Doktor d : doktorlar.values()) {
            if (d.getHastaneAdi().equals(hastane) && d.getBrans().equals(brans)) {
                out.add(d);
            }
        }
        return out;
    }

    // =========================
    // UYGUN SAATLER
    // =========================
    public List<Randevu> queryRandevularByDoktorAdSoyad(String adParca) {
        String q = (adParca == null ? "" : adParca).toLowerCase().trim();
        List<Randevu> out = new ArrayList<>();
        if (q.isEmpty()) return out;

        for (Doktor d : doktorlar.values()) {
            if (d.getAdSoyad().toLowerCase().contains(q)) {
                for (Integer rid : randevuIdsByDoktor.getOrDefault(d.getId(), Collections.emptyList())) {
                    Randevu r = randevular.get(rid);
                    if (r != null) out.add(r);
                }
            }
        }

        out.sort((a, b) -> {
            Doktor da = getDoktor(a.getDoktorId());
            Doktor db = getDoktor(b.getDoktorId());
            String na = da == null ? "" : da.getAdSoyad();
            String nb = db == null ? "" : db.getAdSoyad();
            int c = na.compareToIgnoreCase(nb);
            if (c != 0) return c;
            return a.getTarihSaat().compareTo(b.getTarihSaat());
        });

        return out;
    }

    public List<LocalDateTime> getUygunSaatler(int doktorId, LocalDate gun) {
        List<LocalDateTime> out = new ArrayList<>();
        LocalTime t = LocalTime.of(9, 0);

        while (t.isBefore(LocalTime.of(17, 0))) {
            LocalDateTime dt = LocalDateTime.of(gun, t);
            if (!doluSaatByDoktor
                    .getOrDefault(doktorId, Collections.emptySet())
                    .contains(dt)) {
                out.add(dt);
            }
            t = t.plusMinutes(30);
        }
        return out;
    }
}
