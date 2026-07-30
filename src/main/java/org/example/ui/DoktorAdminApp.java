package org.example.ui;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.model.Doktor;
import org.example.model.Hasta;
import org.example.model.Randevu;
import org.example.model.RandevuDurum;
import org.example.store.DataStore;
import org.example.store.InMemoryStore;
import org.example.util.ValidationUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DoktorAdminApp {

    private final InMemoryStore store;

    private final ObservableList<Doktor> doktorData = FXCollections.observableArrayList();
    private final ObservableList<Hasta> hastaData = FXCollections.observableArrayList();
    private final ObservableList<Randevu> randevuData = FXCollections.observableArrayList();

    private TableView<Doktor> doktorTable;
    private TableView<Hasta> hastaTable;
    private TableView<Randevu> randevuTable;

    public DoktorAdminApp(InMemoryStore store) {
        this.store = store;
    }

    public void start(Stage stage) {

        // oto yenileme
        store.addListener(() -> Platform.runLater(() -> {
            doktorData.setAll(store.getAllDoktorlar());
            hastaData.setAll(store.getAllHastalar());
            refreshRandevuList(false);
        }));

        doktorData.setAll(store.getAllDoktorlar());
        hastaData.setAll(store.getAllHastalar());
        randevuData.setAll(store.getAllRandevular());

        // başlık
        Label title = new Label("Admin Paneli");
        title.getStyleClass().add("page-title");

        TabPane tabs = new TabPane();
        tabs.getStyleClass().add("app-tabs");

        tabs.getTabs().add(new Tab("Doktor Yönetimi", wrapAsScroll(buildDoktorTab())));
        tabs.getTabs().add(new Tab("Hasta Yönetimi", wrapAsScroll(buildHastaTab())));
        tabs.getTabs().add(new Tab("Randevu Yönetimi", wrapAsScroll(buildRandevuTab())));
        tabs.getTabs().forEach(t -> t.setClosable(false));

        VBox root = new VBox(10, title, tabs);
        root.setPadding(new Insets(14));
        root.getStyleClass().add("app-root");

        stage.setTitle("Admin Paneli");

        Scene scene = new Scene(root, 1100, 720);

        // css
        try {
            var url = getClass().getResource("/style/app.css");
            if (url != null) scene.getStylesheets().add(url.toExternalForm());
            else System.out.println("CSS bulunamadı: /style/app.css");
        } catch (Exception ex) {
            System.out.println("CSS yüklenemedi: " + ex.getMessage());
        }

        stage.setScene(scene);
        stage.show();
    }

    private ScrollPane wrapAsScroll(Pane content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setFitToHeight(true);
        sp.getStyleClass().add("scroll-pane-flat");
        return sp;
    }


    private Pane buildDoktorTab() {
        doktorTable = buildDoktorTable();

        TextField adField = new TextField();
        adField.setPromptText("Doktor Ad Soyad");

        TextField bransField = new TextField();
        bransField.setPromptText("Branş");

        TextField hastaneField = new TextField();
        hastaneField.setPromptText("Hastane");

        CheckBox aktifCb = new CheckBox("Aktif");
        aktifCb.setSelected(true);

        Label sonuc = new Label();
        sonuc.getStyleClass().add("status-text");

        Button ekleBtn = new Button("Ekle");
        Button guncelleBtn = new Button("Güncelle (Seçili)");
        Button aktifBtn = new Button("Aktif Yap");
        Button pasifBtn = new Button("Pasif Yap");
        Button silBtn = new Button("Sil (Seçili)");


        ekleBtn.getStyleClass().addAll("btn", "btn-primary");
        guncelleBtn.getStyleClass().addAll("btn", "btn-primary");
        aktifBtn.getStyleClass().addAll("btn", "btn-secondary");
        pasifBtn.getStyleClass().addAll("btn", "btn-secondary");
        silBtn.getStyleClass().addAll("btn", "btn-danger");

        doktorTable.getSelectionModel().selectedItemProperty().addListener((obs, o, d) -> {
            if (d == null) return;
            adField.setText(d.getAdSoyad());
            bransField.setText(d.getBrans());
            hastaneField.setText(d.getHastaneAdi());
            aktifCb.setSelected(d.isAktif());
        });

        ekleBtn.setOnAction(e -> {
            String ad = adField.getText();
            String brans = bransField.getText();
            String hastane = hastaneField.getText();

            if (!ValidationUtil.isValidName(ad)) { sonuc.setText("Doktor adı geçersiz."); return; }
            if (!ValidationUtil.isValidText(brans, 2, 40)) { sonuc.setText("Branş geçersiz."); return; }
            if (!ValidationUtil.isValidText(hastane, 2, 60)) { sonuc.setText("Hastane adı geçersiz."); return; }

            try {
                int did = store.generateDoktorId();
                store.addDoktor(new Doktor(did, ad.trim(), brans.trim(), hastane.trim(), aktifCb.isSelected()));
                DataStore.saveAll(store);
                sonuc.setText("Doktor eklendi ✅");
                clearDoctorForm(adField, bransField, hastaneField, aktifCb);
            } catch (Exception ex) {
                sonuc.setText("Eklenemedi ❌: " + ex.getMessage());
            }
        });

        guncelleBtn.setOnAction(e -> {
            Doktor secili = doktorTable.getSelectionModel().getSelectedItem();
            if (secili == null) { sonuc.setText("Güncellemek için doktor seç."); return; }

            String ad = adField.getText();
            String brans = bransField.getText();
            String hastane = hastaneField.getText();

            if (!ValidationUtil.isValidName(ad)) { sonuc.setText("Doktor adı geçersiz."); return; }
            if (!ValidationUtil.isValidText(brans, 2, 40)) { sonuc.setText("Branş geçersiz."); return; }
            if (!ValidationUtil.isValidText(hastane, 2, 60)) { sonuc.setText("Hastane adı geçersiz."); return; }

            try {
                store.updateDoktor(secili.getId(), ad.trim(), brans.trim(), hastane.trim(), aktifCb.isSelected());
                DataStore.saveAll(store);
                sonuc.setText("Doktor güncellendi ✅");
            } catch (Exception ex) {
                sonuc.setText("Güncellenemedi ❌: " + ex.getMessage());
            }
        });

        aktifBtn.setOnAction(e -> setDoktorDurum(true, sonuc));
        pasifBtn.setOnAction(e -> setDoktorDurum(false, sonuc));

        silBtn.setOnAction(e -> {
            Doktor secili = doktorTable.getSelectionModel().getSelectedItem();
            if (secili == null) { sonuc.setText("Silmek için doktor seç."); return; }

            Alert a = new Alert(Alert.AlertType.CONFIRMATION);
            a.setTitle("Doktor Sil");
            a.setHeaderText("Bu doktor silinecek!");
            a.setContentText("Bu doktora ait TÜM randevular da silinir. Emin misin?");
            if (a.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

            try {
                store.deleteDoktor(secili.getId());
                DataStore.saveAll(store);
                sonuc.setText("Doktor silindi ✅");
            } catch (Exception ex) {
                sonuc.setText("Silinemedi ❌: " + ex.getMessage());
            }
        });

        HBox buttons = new HBox(10, ekleBtn, guncelleBtn, aktifBtn, pasifBtn, silBtn);
        buttons.getStyleClass().add("button-row");

        VBox form = new VBox(12,
                new Label("Doktorlar:"), doktorTable,
                new Label("Form: (seçip güncelle veya yeni ekle)"),
                adField, bransField, hastaneField, aktifCb,
                buttons,
                sonuc
        );
        form.setPadding(new Insets(14));
        form.getStyleClass().add("card");
        return form;
    }

    private void clearDoctorForm(TextField ad, TextField brans, TextField hastane, CheckBox aktif) {
        ad.clear(); brans.clear(); hastane.clear();
        aktif.setSelected(true);
    }

    private void setDoktorDurum(boolean aktif, Label sonuc) {
        Doktor secili = doktorTable.getSelectionModel().getSelectedItem();
        if (secili == null) { sonuc.setText("Önce doktor seç."); return; }
        try {
            store.setDoktorAktif(secili.getId(), aktif);
            DataStore.saveAll(store);
            sonuc.setText("Doktor durumu güncellendi ✅");
        } catch (Exception ex) {
            sonuc.setText("Güncellenemedi ❌: " + ex.getMessage());
        }
    }

    private TableView<Doktor> buildDoktorTable() {
        TableView<Doktor> t = new TableView<>(doktorData);
        t.getStyleClass().add("table");
//        t.getColumns().add(colD("Id", d -> "" + d.getId()));
        t.getColumns().add(colD("Ad Soyad", Doktor::getAdSoyad));
        t.getColumns().add(colD("Branş", Doktor::getBrans));
        t.getColumns().add(colD("Hastane", Doktor::getHastaneAdi));
        t.getColumns().add(colD("Durum", d -> d.isAktif() ? "AKTIF" : "PASIF"));
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPrefHeight(280);
        return t;
    }

    private TableColumn<Doktor, String> colD(String name, java.util.function.Function<Doktor, String> f) {
        TableColumn<Doktor, String> c = new TableColumn<>(name);
        c.setCellValueFactory(v -> new SimpleStringProperty(f.apply(v.getValue())));
        return c;
    }


    private Pane buildHastaTab() {
        hastaTable = buildHastaTable();

        TextField tcField = new TextField();
        tcField.setPromptText("TC (11 hane)");
        tcField.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("\\d*")) tcField.setText(n.replaceAll("[^\\d]", ""));
            if (tcField.getText().length() > 11) tcField.setText(tcField.getText().substring(0, 11));
        });

        TextField adField = new TextField();
        adField.setPromptText("Ad Soyad");

        TextField telField = new TextField();
        telField.setPromptText("Telefon (10-11 hane)");
        telField.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("\\d*")) telField.setText(n.replaceAll("[^\\d]", ""));
            if (telField.getText().length() > 11) telField.setText(telField.getText().substring(0, 11));
        });

        Label sonuc = new Label();
        sonuc.getStyleClass().add("status-text");

        Button ekleBtn = new Button("Ekle");
        Button guncelleBtn = new Button("Güncelle (Seçili)");
        Button silBtn = new Button("Sil (Seçili)");

        // standart class
        ekleBtn.getStyleClass().addAll("btn", "btn-primary");
        guncelleBtn.getStyleClass().addAll("btn", "btn-primary");
        silBtn.getStyleClass().addAll("btn", "btn-danger");

        hastaTable.getSelectionModel().selectedItemProperty().addListener((obs, o, h) -> {
            if (h == null) return;
            tcField.setText(h.getTcKimlik());
            adField.setText(h.getAdSoyad());
            telField.setText(h.getTelefon());
        });

        ekleBtn.setOnAction(e -> {
            String tc = tcField.getText();
            String ad = adField.getText();
            String tel = telField.getText();

            if (!ValidationUtil.isValidTc(tc)) { sonuc.setText("TC 11 haneli ve rakam olmalı."); return; }
            if (!ValidationUtil.isValidName(ad)) { sonuc.setText("Ad Soyad geçersiz."); return; }
            if (!ValidationUtil.isValidPhone(tel)) { sonuc.setText("Telefon 10-11 hane rakam olmalı."); return; }

            try {
                int hid = store.generateHastaId();
                store.addHasta(new Hasta(hid, tc.trim(), ad.trim(), tel.trim()));
                DataStore.saveAll(store);
                sonuc.setText("Hasta eklendi ✅");
                tcField.clear(); adField.clear(); telField.clear();
            } catch (Exception ex) {
                sonuc.setText("Eklenemedi ❌: " + ex.getMessage());
            }
        });

        guncelleBtn.setOnAction(e -> {
            Hasta secili = hastaTable.getSelectionModel().getSelectedItem();
            if (secili == null) { sonuc.setText("Güncellemek için hasta seç."); return; }

            String tc = tcField.getText();
            String ad = adField.getText();
            String tel = telField.getText();

            if (!ValidationUtil.isValidTc(tc)) { sonuc.setText("TC 11 haneli ve rakam olmalı."); return; }
            if (!ValidationUtil.isValidName(ad)) { sonuc.setText("Ad Soyad geçersiz."); return; }
            if (!ValidationUtil.isValidPhone(tel)) { sonuc.setText("Telefon 10-11 hane rakam olmalı."); return; }

            try {
                store.updateHasta(secili.getId(), tc.trim(), ad.trim(), tel.trim());
                DataStore.saveAll(store);
                sonuc.setText("Hasta güncellendi ✅");
            } catch (Exception ex) {
                sonuc.setText("Güncellenemedi ❌: " + ex.getMessage());
            }
        });

        silBtn.setOnAction(e -> {
            Hasta secili = hastaTable.getSelectionModel().getSelectedItem();
            if (secili == null) { sonuc.setText("Silmek için hasta seç."); return; }

            Alert a = new Alert(Alert.AlertType.CONFIRMATION);
            a.setTitle("Hasta Sil");
            a.setHeaderText("Bu hasta silinecek!");
            a.setContentText("Bu hastaya ait TÜM randevular da silinir. Emin misin?");
            if (a.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

            try {
                store.deleteHasta(secili.getId());
                DataStore.saveAll(store);
                sonuc.setText("Hasta silindi ✅");
            } catch (Exception ex) {
                sonuc.setText("Silinemedi ❌: " + ex.getMessage());
            }
        });

        VBox root = new VBox(12,
                new Label("Hastalar:"), hastaTable,
                new Label("Form: (seçip güncelle veya yeni ekle)"),
                tcField, adField, telField,
                new HBox(10, ekleBtn, guncelleBtn, silBtn),
                sonuc
        );
        root.setPadding(new Insets(14));
        root.getStyleClass().add("card");
        return root;
    }

    private TableView<Hasta> buildHastaTable() {
        TableView<Hasta> t = new TableView<>(hastaData);
        t.getStyleClass().add("table");

//        TableColumn<Hasta, String> colId = new TableColumn<>("Id");
//        colId.setCellValueFactory(v -> new SimpleStringProperty(String.valueOf(v.getValue().getId())));

        TableColumn<Hasta, String> colTc = new TableColumn<>("TC");
        colTc.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getTcKimlik()));

        TableColumn<Hasta, String> colAd = new TableColumn<>("Ad Soyad");
        colAd.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getAdSoyad()));

        TableColumn<Hasta, String> colTel = new TableColumn<>("Telefon");
        colTel.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getTelefon()));

        t.getColumns().addAll( colTc, colAd, colTel);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPrefHeight(280);
        return t;
    }


    private Pane buildRandevuTab() {
        randevuTable = buildRandevuTable();

        TextField hastaAraField = new TextField();
        hastaAraField.setPromptText("Hasta adına göre ara (ad soyad)");

        TextField doktorAraField = new TextField();
        doktorAraField.setPromptText("Doktor adına göre ara (ad soyad)");

        Button araBtn = new Button("Ara");
        Button temizleBtn = new Button("Temizle");
        araBtn.getStyleClass().addAll("btn", "btn-primary");
        temizleBtn.getStyleClass().addAll("btn", "btn-secondary");

        CheckBox sortByDoctorCb = new CheckBox("Doktor adına göre sırala");
        sortByDoctorCb.setSelected(false);

        Label sonuc = new Label();
        sonuc.getStyleClass().add("status-text");

        Button refreshBtn = new Button("Yenile");
        Button iptalBtn = new Button("İptal Et (Seçili)");
        Button iptalSilBtn = new Button("İptal Sil (Seçili)");
        refreshBtn.getStyleClass().addAll("btn", "btn-secondary");
        iptalBtn.getStyleClass().addAll("btn", "btn-primary");
        iptalSilBtn.getStyleClass().addAll("btn", "btn-danger");

        DatePicker gunPicker = new DatePicker();
        gunPicker.setPromptText("Yeni gün");

        ComboBox<LocalDateTime> saatCb = new ComboBox<>();
        saatCb.setPromptText("Yeni saat");

        Button saatGuncelleBtn = new Button("Saat Güncelle (Seçili)");
        saatGuncelleBtn.getStyleClass().addAll("btn", "btn-primary");

        Runnable refreshSaatSecenek = () -> {
            saatCb.getItems().clear();
            Randevu r = randevuTable.getSelectionModel().getSelectedItem();
            LocalDate gun = gunPicker.getValue();
            if (r == null || gun == null) return;

            List<LocalDateTime> uygun = store.getUygunSaatler(r.getDoktorId(), gun);

            if (r.getTarihSaat().toLocalDate().equals(gun)) {
                if (!uygun.contains(r.getTarihSaat())) uygun.add(r.getTarihSaat());
                uygun.sort(LocalDateTime::compareTo);
            }
            saatCb.setItems(FXCollections.observableArrayList(uygun));
        };

        araBtn.setOnAction(e -> {
            String hQ = hastaAraField.getText().trim();
            String dQ = doktorAraField.getText().trim();

            if (hQ.isEmpty() && dQ.isEmpty()) {
                refreshRandevuList(sortByDoctorCb.isSelected());
                sonuc.setText("Arama boştu, tüm liste gösterildi.");
                return;
            }

            List<Randevu> list;

            if (!hQ.isEmpty() && !dQ.isEmpty()) {
                List<Randevu> byHasta = store.queryRandevularByHastaAdSoyad(hQ);
                List<Randevu> byDoktor = store.queryRandevularByDoktorAdSoyad(dQ);

                Set<Integer> ids = new HashSet<>();
                for (Randevu r : byHasta) ids.add(r.getId());

                list = new java.util.ArrayList<>();
                for (Randevu r : byDoktor) {
                    if (ids.contains(r.getId())) list.add(r);
                }
            } else if (!hQ.isEmpty()) {
                list = store.queryRandevularByHastaAdSoyad(hQ);
            } else {
                list = store.queryRandevularByDoktorAdSoyad(dQ);
            }

            randevuData.setAll(list);
            sonuc.setText("Sonuç: " + list.size() + " randevu bulundu ✅");
        });

        temizleBtn.setOnAction(e -> {
            hastaAraField.clear();
            doktorAraField.clear();
            sonuc.setText("");
            refreshRandevuList(sortByDoctorCb.isSelected());
        });

        sortByDoctorCb.setOnAction(e -> refreshRandevuList(sortByDoctorCb.isSelected()));
        refreshBtn.setOnAction(e -> refreshRandevuList(sortByDoctorCb.isSelected()));

        randevuTable.getSelectionModel().selectedItemProperty().addListener((obs, o, r) -> {
            if (r == null) return;
            gunPicker.setValue(r.getTarihSaat().toLocalDate());
            refreshSaatSecenek.run();
        });

        gunPicker.setOnAction(e -> refreshSaatSecenek.run());

        iptalBtn.setOnAction(e -> {
            Randevu r = randevuTable.getSelectionModel().getSelectedItem();
            if (r == null) { sonuc.setText("İptal için randevu seç."); return; }
            if (r.getDurum() == RandevuDurum.IPTAL) { sonuc.setText("Zaten iptal."); return; }

            try {
                store.cancelRandevu(r.getId());
                DataStore.saveAll(store);
                sonuc.setText("İptal edildi ✅");
                refreshRandevuList(sortByDoctorCb.isSelected());
            } catch (Exception ex) {
                sonuc.setText("İptal edilemedi ❌: " + ex.getMessage());
            }
        });

        iptalSilBtn.setOnAction(e -> {
            Randevu r = randevuTable.getSelectionModel().getSelectedItem();
            if (r == null) { sonuc.setText("Silmek için randevu seç."); return; }

            try {
                store.deleteIptalRandevu(r.getId());
                DataStore.saveAll(store);
                sonuc.setText("İptal randevu silindi ✅");
                refreshRandevuList(sortByDoctorCb.isSelected());
            } catch (Exception ex) {
                sonuc.setText("Silinemedi ❌: " + ex.getMessage());
            }
        });

        saatGuncelleBtn.setOnAction(e -> {
            Randevu r = randevuTable.getSelectionModel().getSelectedItem();
            if (r == null) { sonuc.setText("Saat güncellemek için randevu seç."); return; }
            if (r.getDurum() == RandevuDurum.IPTAL) { sonuc.setText("İptal randevu güncellenemez."); return; }

            LocalDateTime yeni = saatCb.getValue();
            if (yeni == null) { sonuc.setText("Yeni saat seç."); return; }

            try {
                store.updateRandevuSaat(r.getId(), yeni);
                DataStore.saveAll(store);
                sonuc.setText("Saat güncellendi ✅");
                refreshRandevuList(sortByDoctorCb.isSelected());
            } catch (Exception ex) {
                sonuc.setText("Güncellenemedi ❌: " + ex.getMessage());
            }
        });

        HBox aramaRow = new HBox(10, hastaAraField, doktorAraField, araBtn, temizleBtn);
        aramaRow.getStyleClass().add("filter-row");

        HBox topRow = new HBox(10, sortByDoctorCb, refreshBtn);
        topRow.getStyleClass().add("filter-row");

        VBox root = new VBox(12,
                aramaRow,
                topRow,
                randevuTable,
                new HBox(10, iptalBtn, iptalSilBtn),
                new Separator(),
                new Label("Seçili randevu saat güncelle:"),
                new HBox(10, gunPicker, saatCb, saatGuncelleBtn),
                sonuc
        );
        root.setPadding(new Insets(14));
        root.getStyleClass().add("card");

        refreshRandevuList(sortByDoctorCb.isSelected());
        return root;
    }

    private void refreshRandevuList(boolean sortByDoctorName) {
        List<Randevu> list = sortByDoctorName
                ? store.getAllRandevularSortedByDoktorAd()
                : store.getAllRandevular();

        if (!sortByDoctorName) {
            list.sort((a, b) -> a.getTarihSaat().compareTo(b.getTarihSaat()));
        }

        randevuData.setAll(list);
    }

    private TableView<Randevu> buildRandevuTable() {
        TableView<Randevu> t = new TableView<>(randevuData);
        t.getStyleClass().add("table");

//        TableColumn<Randevu, String> colId = new TableColumn<>("Id");
//        colId.setCellValueFactory(v -> new SimpleStringProperty(String.valueOf(v.getValue().getId())));

        TableColumn<Randevu, String> colHasta = new TableColumn<>("Hasta");
        colHasta.setCellValueFactory(v -> {
            Hasta h = store.getHasta(v.getValue().getHastaId());
            String s = (h == null) ? "-" : (h.getAdSoyad() + " (" + h.getTcKimlik() + ")");
            return new SimpleStringProperty(s);
        });

        TableColumn<Randevu, String> colDoktor = new TableColumn<>("Doktor");
        colDoktor.setCellValueFactory(v -> {
            Doktor d = store.getDoktor(v.getValue().getDoktorId());
            String s = (d == null) ? "-" : d.getAdSoyad();
            return new SimpleStringProperty(s);
        });

        TableColumn<Randevu, String> colBrans = new TableColumn<>("Branş");
        colBrans.setCellValueFactory(v -> {
            Doktor d = store.getDoktor(v.getValue().getDoktorId());
            String s = (d == null) ? "-" : d.getBrans();
            return new SimpleStringProperty(s);
        });

        TableColumn<Randevu, String> colHastane = new TableColumn<>("Hastane");
        colHastane.setCellValueFactory(v -> {
            Doktor d = store.getDoktor(v.getValue().getDoktorId());
            String s = (d == null) ? "-" : d.getHastaneAdi();
            return new SimpleStringProperty(s);
        });

        TableColumn<Randevu, String> colTarih = new TableColumn<>("Tarih-Saat");
        colTarih.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getTarihSaat().toString()));

        TableColumn<Randevu, String> colDurum = new TableColumn<>("Durum");
        colDurum.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getDurum().name()));

        t.getColumns().addAll( colHasta, colDoktor, colBrans, colHastane, colTarih, colDurum);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPrefHeight(360);
        return t;
    }
}
