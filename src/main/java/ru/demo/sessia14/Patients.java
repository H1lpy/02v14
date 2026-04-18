package ru.demo.sessia14;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Patients extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("patient-view.fxml"));
        Scene scene = new Scene(loader.load(), 800, 400);
        stage.setTitle("Пациенты");
        stage.setScene(scene);
        stage.show();
    }
}
