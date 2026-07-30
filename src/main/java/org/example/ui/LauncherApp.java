package org.example.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.store.DataStore;
import org.example.store.InMemoryStore;

public class LauncherApp extends Application {

    private final InMemoryStore store = new InMemoryStore();

    @Override
    public void start(Stage stage) {

        //  Verileri yükle
        try {
            DataStore.loadAll(store);
        } catch (Exception e) {
            System.out.println("Load hatası: " + e.getMessage());
        }

        Label title = new Label("Hastane Randevu Sistemi");
        title.getStyleClass().add("title");

        Label sub = new Label("Lütfen giriş panelini seçin");
        sub.getStyleClass().add("muted");

        Button hastaBtn = new Button("Randevu Paneli");
        Button adminBtn = new Button("Yönetim Paneli");

        // butonlar tam genişlik
        hastaBtn.setMaxWidth(Double.MAX_VALUE);
        adminBtn.setMaxWidth(Double.MAX_VALUE);

        // css class
        hastaBtn.getStyleClass().add("btn-primary");
        adminBtn.getStyleClass().add("btn-danger"); // istersen btn-primary yap

        hastaBtn.setOnAction(e -> {
            try {
                new HastaRandevuApp(store).start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        adminBtn.setOnAction(e -> {
            try {
                new DoktorAdminApp(store).start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        //  kart özellik
        VBox content = new VBox(14, title, sub, hastaBtn, adminBtn);
        content.setPadding(new Insets(22));
        content.setAlignment(Pos.TOP_LEFT);
        content.getStyleClass().addAll("card");

        // panel boyut
        content.setPrefWidth(520);
        content.setMaxWidth(560);

        //  stackpane arkaplan + ortalama
        StackPane root = new StackPane(content);
        root.setPadding(new Insets(28));
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("launcher-root");


        Scene scene = new Scene(root, 1000, 600);
        scene.setFill(Color.web("#0b1220"));
        scene.getStylesheets().add(
                getClass().getResource("/style/app.css").toExternalForm()
        );

        stage.setTitle("Giriş");
        stage.setScene(scene);

        stage.setMinWidth(820);
        stage.setMinHeight(520);

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
