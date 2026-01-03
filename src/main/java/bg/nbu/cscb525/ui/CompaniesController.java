package bg.nbu.cscb525.ui;

import bg.nbu.cscb525.model.Company;
import bg.nbu.cscb525.service.CompanyService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.Optional;

public class CompaniesController {

    private final CompanyService service = new CompanyService();
    private final ObservableList<Company> data = FXCollections.observableArrayList();

    @FXML private ComboBox<String> sortCombo;

    @FXML private TableView<Company> table;
    @FXML private TableColumn<Company, Integer> colId;
    @FXML private TableColumn<Company, String> colName;
    @FXML private TableColumn<Company, Double> colRevenue;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colRevenue.setCellValueFactory(new PropertyValueFactory<>("revenue"));

        table.setItems(data);

        sortCombo.setItems(FXCollections.observableArrayList(
                "Default",
                "Name (A-Z)",
                "Revenue (High-Low)"
        ));
        sortCombo.getSelectionModel().selectFirst();

        sortCombo.setOnAction(e -> loadCompanies());

        loadCompanies();
    }

    @FXML
    private void onRefresh() {
        loadCompanies();
    }

    @FXML
    private void onAdd() {
        Optional<CompanyInput> input = showCompanyDialog("Add Company", "", 0.0);
        if (input.isEmpty()) return;

        try {
            service.create(input.get().name(), input.get().revenue());
            loadCompanies();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onEdit() {
        Company selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a company first.");
            return;
        }

        Optional<CompanyInput> input = showCompanyDialog(
                "Edit Company",
                selected.getName(),
                selected.getRevenue()
        );
        if (input.isEmpty()) return;

        try {
            service.update(selected.getId(), input.get().name(), input.get().revenue());
            loadCompanies();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Company selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a company first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete company?");
        confirm.setContentText("Company: " + selected.getName());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            service.delete(selected.getId());
            loadCompanies();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void loadCompanies() {
        try {
            String sort = sortCombo.getSelectionModel().getSelectedItem();
            if (sort == null) sort = "Default";

            var list = switch (sort) {
                case "Name (A-Z)" -> service.getCompaniesOrderedByName();
                case "Revenue (High-Low)" -> service.getCompaniesOrderedByRevenue();
                default -> service.getCompaniesDefault();
            };

            data.setAll(list);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // --- Dialog helpers ---

    private record CompanyInput(String name, double revenue) {}

    private Optional<CompanyInput> showCompanyDialog(String title, String initName, double initRevenue) {
        Dialog<CompanyInput> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField nameField = new TextField(initName);
        TextField revenueField = new TextField(String.valueOf(initRevenue));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.addRow(0, new Label("Name:"), nameField);
        grid.addRow(1, new Label("Revenue:"), revenueField);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;

            String name = nameField.getText();
            double revenue;

            try {
                revenue = Double.parseDouble(revenueField.getText().trim());
            } catch (Exception e) {
                throw new IllegalArgumentException("Revenue must be a number.");
            }

            return new CompanyInput(name, revenue);
        });

        try {
            return dialog.showAndWait();
        } catch (Exception ex) {
            // Ако resultConverter хвърли IllegalArgumentException
            showError(ex.getMessage());
            return Optional.empty();
        }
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
