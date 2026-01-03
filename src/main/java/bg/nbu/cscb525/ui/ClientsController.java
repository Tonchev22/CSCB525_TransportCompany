package bg.nbu.cscb525.ui;

import bg.nbu.cscb525.model.Client;
import bg.nbu.cscb525.model.Company;
import bg.nbu.cscb525.service.ClientService;
import bg.nbu.cscb525.service.CompanyService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ClientsController {

    private final ClientService clientService = new ClientService();
    private final CompanyService companyService = new CompanyService();

    private final ObservableList<Client> data = FXCollections.observableArrayList();
    private final Map<Integer, String> companyNameById = new HashMap<>();
    private List<Company> companiesCache = List.of();

    @FXML private TableView<Client> table;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colCompany;
    @FXML private TableColumn<Client, String> colName;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, String> colPhone;
    @FXML private TableColumn<Client, Boolean> colPaid;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPaid.setCellValueFactory(new PropertyValueFactory<>("hasPaid"));

        // Company name column (derived from companyId)
        colCompany.setCellValueFactory(cell -> {
            Client c = cell.getValue();
            String name = companyNameById.getOrDefault(c.getCompanyId(), "N/A");
            return new javafx.beans.property.SimpleStringProperty(name);
        });

        // Paid column as Yes/No
        colPaid.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean paid, boolean empty) {
                super.updateItem(paid, empty);
                if (empty || paid == null) setText(null);
                else setText(paid ? "Yes" : "No");
            }
        });

        table.setItems(data);

        reloadCompanies();
        loadClients();
    }

    @FXML
    private void onRefresh() {
        reloadCompanies();
        loadClients();
    }

    @FXML
    private void onAdd() {
        if (companiesCache.isEmpty()) {
            showInfo("Add at least one company first (Companies tab).");
            return;
        }

        Optional<ClientInput> input = showClientDialog("Add Client", null);
        if (input.isEmpty()) return;

        try {
            ClientInput i = input.get();
            clientService.create(i.companyId(), i.name(), i.email(), i.phone(), i.hasPaid());
            loadClients();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onEdit() {
        Client selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a client first.");
            return;
        }
        if (companiesCache.isEmpty()) {
            showInfo("Add at least one company first (Companies tab).");
            return;
        }

        Optional<ClientInput> input = showClientDialog("Edit Client", selected);
        if (input.isEmpty()) return;

        try {
            ClientInput i = input.get();
            clientService.update(selected.getId(), i.companyId(), i.name(), i.email(), i.phone(), i.hasPaid());
            loadClients();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Client selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a client first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete client?");
        confirm.setContentText("Client: " + selected.getName());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            clientService.delete(selected.getId());
            loadClients();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void reloadCompanies() {
        companiesCache = companyService.getCompaniesOrderedByName();
        companyNameById.clear();
        for (Company c : companiesCache) {
            companyNameById.put(c.getId(), c.getName());
        }
    }

    private void loadClients() {
        try {
            data.setAll(clientService.getAll());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // --- Dialog ---

    private record ClientInput(int companyId, String name, String email, String phone, boolean hasPaid) {}

    private Optional<ClientInput> showClientDialog(String title, Client initial) {
        Dialog<ClientInput> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Company> companyCombo = new ComboBox<>();
        companyCombo.setItems(FXCollections.observableArrayList(companiesCache));
        companyCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Company c) { return c == null ? "" : c.getName(); }
            @Override public Company fromString(String s) { return null; }
        });

        TextField nameField = new TextField(initial == null ? "" : initial.getName());
        TextField emailField = new TextField(initial == null ? "" : safe(initial.getEmail()));
        TextField phoneField = new TextField(initial == null ? "" : safe(initial.getPhone()));
        CheckBox paidCheck = new CheckBox("Has paid");
        paidCheck.setSelected(initial != null && initial.isHasPaid());

        if (initial != null) {
            Company match = companiesCache.stream()
                    .filter(c -> c.getId() == initial.getCompanyId())
                    .findFirst()
                    .orElse(null);
            companyCombo.getSelectionModel().select(match);
        } else {
            companyCombo.getSelectionModel().selectFirst();
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.addRow(0, new Label("Company:"), companyCombo);
        grid.addRow(1, new Label("Name:"), nameField);
        grid.addRow(2, new Label("Email:"), emailField);
        grid.addRow(3, new Label("Phone:"), phoneField);
        grid.addRow(4, new Label(""), paidCheck);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;

            Company company = companyCombo.getSelectionModel().getSelectedItem();
            if (company == null) throw new IllegalArgumentException("Company is required.");

            return new ClientInput(
                    company.getId(),
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    paidCheck.isSelected()
            );
        });

        try {
            return dialog.showAndWait();
        } catch (Exception ex) {
            showError(ex.getMessage());
            return Optional.empty();
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText("Operation failed");
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Info");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}