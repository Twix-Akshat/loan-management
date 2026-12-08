package com.loanmanagement.controller;

import com.loanmanagement.model.Client;
import com.loanmanagement.service.ClientService;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ClientController {

    private static final Logger LOG = Logger.getLogger(ClientController.class.getName());

    private final ClientService clientService;

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Button saveButton;
    @FXML private ProgressIndicator progress;
    @FXML private Label messageLabel;
    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, Long> idColumn;
    @FXML private TableColumn<Client, String> firstNameColumn;
    @FXML private TableColumn<Client, String> lastNameColumn;
    @FXML private TableColumn<Client, String> emailColumn;
    @FXML private TableColumn<Client, String> phoneColumn;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(
                c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        firstNameColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().getFirstName()));
        lastNameColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().getLastName()));
        emailColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().getEmail()));
        phoneColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getPhone() == null ? "" : c.getValue().getPhone()));
        refreshClients();
    }

    @FXML
    private void saveClient() {
        Client client = new Client(firstNameField.getText(), lastNameField.getText(),
                emailField.getText(), phoneField.getText());
        Task<Client> task = new Task<>() {
            @Override
            protected Client call() {
                return clientService.registerClient(client); // runs off the UI thread
            }
        };
        runInBackground(task, "Saving...", saved -> {
            clearForm();
            showMessage("Client saved.", false);
            refreshClients();
        });
    }

    private void refreshClients() {
        Task<List<Client>> task = new Task<>() {
            @Override
            protected List<Client> call() {
                return clientService.findAll();
            }
        };
        runInBackground(task, null, clients ->
                clientTable.setItems(FXCollections.observableArrayList(clients)));
    }

    private <T> void runInBackground(Task<T> task, String busyText,
                                     Consumer<T> onSuccess) {
        setBusy(true);
        if (busyText != null) {
            showMessage(busyText, false);
        }
        task.setOnSucceeded(event -> { // JavaFX calls these on the UI thread
            setBusy(false);
            onSuccess.accept(task.getValue());
        });
        task.setOnFailed(event -> {
            setBusy(false);
            showError(task.getException());
        });
        Thread worker = new Thread(task, "db-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private void showError(Throwable ex) {
        if (ex instanceof IllegalArgumentException) { // expected, user-fixable
            showMessage(ex.getMessage(), true);
        } else { // unexpected: log details
            showMessage("Database operation failed.", true);
            LOG.log(Level.SEVERE, "Database operation failed", ex);
        }
    }

    private void showMessage(String text, boolean error) {
        messageLabel.setStyle(
                error ? "-fx-text-fill: #b00020;" : "-fx-text-fill: #1b5e20;");
        messageLabel.setText(text);
    }

    private void setBusy(boolean busy) {
        saveButton.setDisable(busy);
        progress.setVisible(busy);
    }

    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        phoneField.clear();
    }
}