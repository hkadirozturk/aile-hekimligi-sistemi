package org.example.ui;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class HastaRandevuApp {

    private final InMemoryStore store;

    private final ObservableList<Randevu> randevuData = FXCollections.observableArrayList();
    private TableView<Randevu> table;

    public HastaRandevuApp(InMemoryStore store) {
        this.store = store;
    }

    public void start(Stage stage) {


        Label title = new Label("Hasta Paneli");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Randevu oluştur, görüntüle, iptal et");
        subtitle.getStyleClass().add("page-subtitle");

        VBox headerTexts = new VBox(2, title, subtitle);
        headerTexts.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(headerTexts);
        header.getStyleClass().add("header-bar");
        header.setPadding(new Insets(14, 16, 14, 16));

        // kontrol form
        ComboBox<Hasta> hastaCb = new ComboBox<>();
        hastaCb.setPromptText("Hasta seç");
        hastaCb.setMaxWidth(Double.MAX_VALUE);


        hastaCb.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Hasta h, boolean empty) {
                super.updateItem(h, empty);
                setText(empty || h == null ? "" : (h.getAdSoyad() + " (" + h.getTcKimlik() + ")"));
            }
        });
        hastaCb.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Hasta h, boolean empty) {
                super.updateItem(h, empty);
                setText(empty || h == null ? "" : (h.getAdSoyad() + " (" + h.getTcKimlik() + ")"));
            }
        });

        Label hastaInfo = new Label("Hasta: (seç)");
        hastaInfo.getStyleClass().add("muted");

        ComboBox<String> hastaneCb = new ComboBox<>();
        hastaneCb.setPromptText("Hastane seç");
        hastaneCb.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> bransCb = new ComboBox<>();
        bransCb.setPromptText("Branş seç");
        bransCb.setMaxWidth(Double.MAX_VALUE);

        ComboBox<Doktor> doktorCb = new ComboBox<>();
        doktorCb.setPromptText("Doktor seç");
        doktorCb.setMaxWidth(Double.MAX_VALUE);

        DatePicker gunPicker = new DatePicker();
        gunPicker.setPromptText("Gün seç");
        gunPicker.setMaxWidth(Double.MAX_VALUE);

        ComboBox<LocalDateTime> saatCb = new ComboBox<>();
        saatCb.setPromptText("Saat seç");
        saatCb.setMaxWidth(Double.MAX_VALUE);

        Button randevuAlBtn = new Button("Randevu Al");
        Button iptalBtn = new Button("Seçili Randevuyu İptal Et");
        randevuAlBtn.getStyleClass().add("primary");
        iptalBtn.getStyleClass().add("danger");

        Label sonuc = new Label();
        sonuc.getStyleClass().add("status-text");


        table = buildTable();
        table.setItems(randevuData);


        doktorCb.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(Doktor d, boolean empty) {
                super.updateItem(d, empty);
                setText(empty || d == null ? "" : (d.getAdSoyad() + " (" + d.getBrans() + ")"));
            }
        });
        doktorCb.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Doktor d, boolean empty) {
                super.updateItem(d, empty);
                setText(empty || d == null ? "" : (d.getAdSoyad() + " (" + d.getBrans() + ")"));
            }
        });


        saatCb.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(LocalDateTime dt, boolean empty) {
                super.updateItem(dt, empty);
                setText(empty || dt == null ? "" : dt.toLocalTime().toString());
            }
        });
        saatCb.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(LocalDateTime dt, boolean empty) {
                super.updateItem(dt, empty);
                setText(empty || dt == null ? "" : dt.toLocalTime().toString());
            }
        });


        Runnable refreshHastalar = () -> {
            List<Hasta> list = store.getAllHastalar();
            list.sort((a, b) -> a.getAdSoyad().compareToIgnoreCase(b.getAdSoyad()));
            Hasta secili = hastaCb.getValue();

            hastaCb.setItems(FXCollections.observableArrayList(list));

            if (secili != null) {
                for (Hasta h : list) {
                    if (h.getId() == secili.getId()) {
                        hastaCb.setValue(h);
                        break;
                    }
                }
            }
        };

        Runnable refreshTable = () -> {
            Hasta h = hastaCb.getValue();
            if (h == null) {
                randevuData.clear();
                return;
            }
            List<Randevu> list = store.queryRandevularByHastaId(h.getId());
            list.sort((a, b) -> a.getTarihSaat().compareTo(b.getTarihSaat()));
            randevuData.setAll(list);
        };

        Runnable refreshSaatler = () -> {
            saatCb.getItems().clear();
            Doktor d = doktorCb.getValue();
            LocalDate gun = gunPicker.getValue();
            if (d != null && gun != null) {
                saatCb.setItems(FXCollections.observableArrayList(store.getUygunSaatler(d.getId(), gun)));
            }
        };

        Runnable refreshHastaneler = () ->
                hastaneCb.setItems(FXCollections.observableArrayList(store.getHastaneAdlari()));


        store.addListener(() -> Platform.runLater(() -> {
            refreshHastalar.run();
            refreshHastaneler.run();
            refreshTable.run();
            refreshSaatler.run();
        }));


        refreshHastalar.run();
        refreshHastaneler.run();


        hastaCb.setOnAction(e -> {
            Hasta h = hastaCb.getValue();
            if (h == null) {
                hastaInfo.setText("Hasta: (seç)");
                randevuData.clear();
                return;
            }
            hastaInfo.setText("Hasta: " + h.getAdSoyad() + " (TC=" + h.getTcKimlik() + ")");
            sonuc.setText("");
            refreshTable.run();
        });


        hastaneCb.setOnAction(e -> {
            String hastane = hastaneCb.getValue();
            bransCb.getItems().clear();
            doktorCb.getItems().clear();
            saatCb.getItems().clear();

            if (hastane != null) {
                bransCb.setItems(FXCollections.observableArrayList(store.getBranslarByHastane(hastane)));
            }
        });


        bransCb.setOnAction(e -> {
            String hastane = hastaneCb.getValue();
            String brans = bransCb.getValue();
            doktorCb.getItems().clear();
            saatCb.getItems().clear();

            if (hastane != null && brans != null) {
                List<Doktor> doktorlar = store.getDoktorlarByHastaneBrans(hastane, brans);
                doktorlar.removeIf(d -> !d.isAktif()); // sadece aktif doktorlar
                doktorCb.setItems(FXCollections.observableArrayList(doktorlar));
            }
        });

        doktorCb.setOnAction(e -> refreshSaatler.run());
        gunPicker.setOnAction(e -> refreshSaatler.run());


        randevuAlBtn.setOnAction(e -> {
            Hasta h = hastaCb.getValue();
            if (h == null) {
                sonuc.setText("Önce hasta seçmelisin.");
                return;
            }

            Doktor d = doktorCb.getValue();
            LocalDateTime dt = saatCb.getValue();

            if (d == null || dt == null) {
                showAlert(Alert.AlertType.ERROR,
                        "Uyarı",
                        "Hastane/branş/doktor/gün/saat seçmelisin.");
                return;
            }

            if (dt.isBefore(LocalDateTime.now())) {
                showAlert(Alert.AlertType.ERROR,
                        "Geçersiz Tarih",
                        "Geçmiş bir saate randevu alınamaz.");
                return;
            }

            try {
                int rid = store.createRandevuAktif(h.getId(), d.getId(), dt);
                DataStore.saveAll(store);

                sonuc.setText("Randevu alındı ✅ (randevuId=" + rid + ")");
                refreshSaatler.run();
                refreshTable.run();
            } catch (Exception ex) {
                sonuc.setText("Randevu alınamadı ❌: " + ex.getMessage());
            }
        });

        // İptal
        iptalBtn.setOnAction(e -> {
            Randevu secili = table.getSelectionModel().getSelectedItem();

            if (secili == null) {
                sonuc.setText("İptal etmek için tablodan randevu seç.");
                return;
            }
            if (secili.getDurum() == RandevuDurum.IPTAL) {
                sonuc.setText("Bu randevu zaten iptal edilmiş.");
                return;
            }

            try {
                store.cancelRandevu(secili.getId());
                DataStore.saveAll(store);

                sonuc.setText("Randevu iptal edildi ✅");
                refreshSaatler.run();
                refreshTable.run();
            } catch (Exception ex) {
                sonuc.setText("İptal edilemedi ❌: " + ex.getMessage());
            }
        });

        // layout
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);

        int row = 0;
        form.add(new Label("Hasta"), 0, row);
        form.add(hastaCb, 1, row, 3, 1);

        row++;
        form.add(hastaInfo, 1, row, 3, 1);

        row++;
        form.add(new Label("Hastane"), 0, row);
        form.add(hastaneCb, 1, row, 3, 1);

        row++;
        form.add(new Label("Branş"), 0, row);
        form.add(bransCb, 1, row, 3, 1);

        row++;
        form.add(new Label("Doktor"), 0, row);
        form.add(doktorCb, 1, row, 3, 1);

        row++;
        form.add(new Label("Gün"), 0, row);
        form.add(gunPicker, 1, row);
        form.add(new Label("Saat"), 2, row);
        form.add(saatCb, 3, row);

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setPrefWidth(90);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPrefWidth(60);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c0, c1, c2, c3);

        HBox buttons = new HBox(10, randevuAlBtn, iptalBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(12, form, buttons, sonuc, new Label("Randevular"), table);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));

        VBox content = new VBox(12, card);
        content.getStyleClass().add("content");
        content.setPadding(new Insets(16));

        BorderPane layout = new BorderPane();
        layout.setTop(header);
        layout.setCenter(content);

        StackPane root = new StackPane(layout);
        root.getStyleClass().add("app-root");


        stage.setTitle("Hasta - Randevu Al");

        Scene scene = new Scene(root, 980, 640);

        URL css = getClass().getResource("/style/app.css");
        if (css == null) {
            System.out.println("❌ CSS bulunamadı: /style/app.css (resources içine koymalısın)");
        } else {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setScene(scene);
        stage.show();
    }
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private TableView<Randevu> buildTable() {
        TableView<Randevu> t = new TableView<>();

        TableColumn<Randevu, String> colId = new TableColumn<>("RandevuId");
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));

        TableColumn<Randevu, String> colHastane = new TableColumn<>("Hastane");
        colHastane.setCellValueFactory(c -> {
            Doktor d = store.getDoktor(c.getValue().getDoktorId());
            String v = (d == null) ? "-" : d.getHastaneAdi();
            return new SimpleStringProperty(v);
        });

        TableColumn<Randevu, String> colBrans = new TableColumn<>("Branş");
        colBrans.setCellValueFactory(c -> {
            Doktor d = store.getDoktor(c.getValue().getDoktorId());
            String v = (d == null) ? "-" : d.getBrans();
            return new SimpleStringProperty(v);
        });

        TableColumn<Randevu, String> colDoktor = new TableColumn<>("Doktor");
        colDoktor.setCellValueFactory(c -> {
            Doktor d = store.getDoktor(c.getValue().getDoktorId());
            String v = (d == null) ? "-" : d.getAdSoyad();
            return new SimpleStringProperty(v);
        });

        TableColumn<Randevu, String> colTarihSaat = new TableColumn<>("Tarih-Saat");
        colTarihSaat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTarihSaat().toString()));

        TableColumn<Randevu, String> colDurum = new TableColumn<>("Durum");
        colDurum.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDurum().name()));

        t.getColumns().addAll(colId, colHastane, colBrans, colDoktor, colTarihSaat, colDurum);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPrefHeight(320);
        return t;
    }
}
