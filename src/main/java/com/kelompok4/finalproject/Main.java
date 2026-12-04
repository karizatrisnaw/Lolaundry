package com.kelompok4.finalproject;

import com.kelompok4.finalproject.util.Navigator;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Titik awal aplikasi Lolaundry (JavaFX).
 * Main class untuk mvn javafx:run.
 */
public class Main extends Application {

    /** Ukuran frame di Figma. */
    public static final double LEBAR_DESAIN = 1440;
    public static final double TINGGI_DESAIN = 1024;

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();
        Navigator.init(root);

        // Ukuran jendela mengikuti desain, tapi tidak lebih besar dari layar
        Rectangle2D layar = Screen.getPrimary().getVisualBounds();
        double lebar = Math.min(LEBAR_DESAIN, layar.getWidth());
        double tinggi = Math.min(TINGGI_DESAIN, layar.getHeight());

        Scene scene = new Scene(root, lebar, tinggi);
        scene.getStylesheets().add(getClass().getResource("/com/kelompok4/finalproject/css/style.css").toExternalForm());

        Navigator.goTo("login");

        stage.setTitle("Lolaundry");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/com/kelompok4/finalproject/images/laundry.png")));
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
