package com.loanmanagement;

import com.loanmanagement.config.JpaUtil;
import com.loanmanagement.controller.ClientController;
import com.loanmanagement.dao.impl.JpaClientDAO;
import com.loanmanagement.service.ClientService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Composition root: Main assembles the dependencies
        ClientService service = new ClientService(new JpaClientDAO());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/clients.fxml"));
        loader.setControllerFactory(type -> {
            if (type == ClientController.class) {
                return new ClientController(service);
            }
            throw new IllegalArgumentException("Unknown controller: " + type);
        });

        Parent root = loader.load();
        stage.setTitle("Loan Management System - Clients");
        stage.setScene(new Scene(root, 820, 560));
        stage.show();
    }

    @Override
    public void stop() {
        JpaUtil.shutdown(); // close the EntityManagerFactory once, at shutdown
    }

    public static void main(String[] args) {
        launch(args);
    }
}