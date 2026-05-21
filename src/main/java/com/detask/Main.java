package com.detask;

import com.detask.util.IconGenerator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Catch all uncaught exceptions and print them
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            System.err.println("=== UNCAUGHT EXCEPTION in thread " + t.getName() + " ===");
            e.printStackTrace(System.err);
        });

        ClassLoader cl = getClass().getClassLoader();
        URL url = cl.getResource("fxml/StartPage.fxml");
        FXMLLoader loader = new FXMLLoader(url);
        loader.setClassLoader(cl);
        Parent root = loader.load();

        URL cssUrl = cl.getResource("css/styles.css");
        Scene scene = new Scene(root);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("DeTask — Система управления проектами");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(IconGenerator.getAppIcon());
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
