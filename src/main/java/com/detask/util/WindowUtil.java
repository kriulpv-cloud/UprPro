package com.detask.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URL;

/**
 * Helper to open FXML windows with correct classloader (works in unnamed module).
 */
public class WindowUtil {

    private WindowUtil() {}

    public static FXMLLoader openWindow(String fxmlPath, String title,
                                        boolean modal, Window owner) throws Exception {
        return openWindow(fxmlPath, title, modal, owner, -1, -1, false);
    }

    public static FXMLLoader openResizableWindow(String fxmlPath, String title) throws Exception {
        return openWindow(fxmlPath, title, false, null, 1100, 680, true);
    }

    public static FXMLLoader openWindow(String fxmlPath, String title,
                                        boolean modal, Window owner,
                                        double width, double height,
                                        boolean resizable) throws Exception {
        ClassLoader cl = WindowUtil.class.getClassLoader();
        URL url = cl.getResource(fxmlPath.startsWith("/") ? fxmlPath.substring(1) : fxmlPath);
        if (url == null) {
            // fallback: try as absolute resource
            url = WindowUtil.class.getResource(fxmlPath);
        }
        if (url == null) {
            throw new IllegalArgumentException("FXML not found: " + fxmlPath);
        }

        FXMLLoader loader = new FXMLLoader(url);
        loader.setClassLoader(cl);
        Parent root;
        try {
            root = loader.load();
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            System.err.println("=== FXML LOAD ERROR: " + fxmlPath + " ===");
            System.err.println(sw);
            throw e;
        }

        Stage stage = new Stage();
        if (modal && owner != null) {
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(owner);
        }

        Scene scene;
        if (width > 0 && height > 0) {
            scene = new Scene(root, width, height);
        } else {
            scene = new Scene(root);
        }

        URL cssUrl = cl.getResource("css/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle(title);
        stage.setResizable(resizable);
        if (resizable) {
            stage.setMinWidth(900);
            stage.setMinHeight(600);
        }
        stage.setScene(scene);
        // Set app icon
        try {
            stage.getIcons().add(IconGenerator.getAppIcon());
        } catch (Exception ignored) {}
        stage.show();
        return loader;
    }
}
