//package org.example;
//
//import javafx.application.Application;
//import javafx.scene.Scene;
//import javafx.scene.control.Button;
//import javafx.scene.control.Label;
//import javafx.scene.layout.VBox;
//import javafx.stage.Stage;
//
//public class Main extends Application {
//
//    @Override
//    public void start(Stage stage) {
//        Label label = new Label("Arayüz geliyor mu?");
//        Button button = new Button("Tıkla");
//
//        button.setOnAction(e ->
//                label.setText("EVET, JavaFX arayüz çalışıyor ✅")
//        );
//
//        VBox root = new VBox(15, label, button);
//        root.setStyle("-fx-padding: 20; -fx-alignment: center;");
//
//        Scene scene = new Scene(root, 350, 200);
//        stage.setTitle("JavaFX Basit Test");
//        stage.setScene(scene);
//        stage.show();
//    }
//
//    public static void main(String[] args) {
//        launch();
//    }
//}
