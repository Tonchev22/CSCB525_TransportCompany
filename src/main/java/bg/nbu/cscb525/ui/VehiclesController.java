package bg.nbu.cscb525.ui;

import bg.nbu.cscb525.model.Company;
import bg.nbu.cscb525.model.Vehicle;
import bg.nbu.cscb525.service.CompanyService;
import bg.nbu.cscb525.service.VehicleService;
import javafx.beans.property.SimpleStringProperty;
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

public class VehiclesController {

    private final VehicleService vehicleService = new VehicleService();
    private final CompanyService companyService = new CompanyService();

    private final ObservableList<Vehicle> data = FXCollections.observableArrayList();
    private final Map<Integer, String> companyNameById = new HashMap<>();
    private List<Company> companiesCache = List.of();

    @FXML private TableView<Vehicle> table;

    @FXML private TableColumn<Vehicle, Integer> colId;
    @FXML private TableColumn<Vehicle, String> colCompany;
    @FXML private TableColumn<Vehicle, String> colType;
    @FXML private TableColumn<Vehicle, String> colPlate;
    @FXML private TableColumn<Vehicle, Integer> colCapPeople;
    @FXML private TableColumn<Vehicle, Double> colCapWeight;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPlate.setCellValueFactory(new PropertyValueFactory<>("plate"));
        colCapPeople.setCellValueFactory(new PropertyValueFactory<>("capacityPeople"));
        colCapWeight.setCellValueFactory(new PropertyValueFactory<>("capacityWeight"));

        colCompany.setCellValueFactory(cell -> {
            Vehicle v = cell.getValue();
            String name = companyNameById.getOrDefault(v.getCompanyId(), "N/A");
            return new SimpleStringProperty(name);
        });

        table.setItems(data);

        reloadCompanies();
        loadVehicles();
    }

    @FXML
    private void onRefresh() {
        reloadCompanies();
        loadVehicles();
    }

    @FXML
    private void onAdd() {
        if (companiesCache.isEmpty()) {
            showInfo("Add at least one company first (Companies tab).");
            return;
        }

        Optional<VehicleInput> input = showVehicleDialog("Add Vehicle", null);
        if (input.isEmpty()) return;

        try {
            VehicleInput i = input.get();
            vehicleService.create(i.companyId(), i.type(), i.plate(), i.capacityPeople(), i.capacityWeight());
            loadVehicles();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onEdit() {
        Vehicle selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a vehicle first.");
            return;
        }
        if (companiesCache.isEmpty()) {
            showInfo("Add at least one company first (Companies tab).");
            return;
        }

        Optional<VehicleInput> input = showVehicleDialog("Edit Vehicle", selected);
        if (input.isEmpty()) return;

        try {
            VehicleInput i = input.get();
            vehicleService.update(selected.getId(), i.companyId(), i.type(), i.plate(), i.capacityPeople(), i.capacityWeight());
            loadVehicles();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Vehicle selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a vehicle first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete vehicle?");
        confirm.setContentText("Vehicle: " + selected.getPlate());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            vehicleService.delete(selected.getId());
            loadVehicles();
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

    private void loadVehicles() {
        try {
            data.setAll(vehicleService.getAll());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private record VehicleInput(int companyId, String type, String plate, Integer capacityPeople, Double capacityWeight) {}

    private Optional<VehicleInput> showVehicleDialog(String title, Vehicle initial) {
        Dialog<VehicleInput> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Company> companyCombo = new ComboBox<>();
        companyCombo.setItems(FXCollections.observableArrayList(companiesCache));
        companyCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Company c) { return c == null ? "" : c.getName(); }
            @Override public Company fromString(String s) { return null; }
        });

        TextField typeField = new TextField(initial == null ? "" : safe(initial.getType()));
        TextField plateField = new TextField(initial == null ? "" : safe(initial.getPlate()));
        TextField capPeopleField = new TextField(initial == null || initial.getCapacityPeople() == null ? "" : String.valueOf(initial.getCapacityPeople()));
        TextField capWeightField = new TextField(initial == null || initial.getCapacityWeight() == null ? "" : String.valueOf(initial.getCapacityWeight()));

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
        grid.addRow(1, new Label("Type:"), typeField);
        grid.addRow(2, new Label("Plate:"), plateField);
        grid.addRow(3, new Label("Capacity (people):"), capPeopleField);
        grid.addRow(4, new Label("Capacity (weight):"), capWeightField);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;

            Company company = companyCombo.getSelectionModel().getSelectedItem();
            if (company == null) throw new IllegalArgumentException("Company is required.");

            Integer capPeople = parseIntOrNull(capPeopleField.getText());
            Double capWeight = parseDoubleOrNull(capWeightField.getText());

            return new VehicleInput(
                    company.getId(),
                    typeField.getText(),
                    plateField.getText(),
                    capPeople,
                    capWeight
            );
        });

        try {
            return dialog.showAndWait();
        } catch (Exception ex) {
            showError(ex.getMessage());
            return Optional.empty();
        }
    }

    private Integer parseIntOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        try { return Integer.parseInt(t); }
        catch (Exception e) { throw new IllegalArgumentException("Capacity (people) must be an integer."); }
    }

    private Double parseDoubleOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        try { return Double.parseDouble(t); }
        catch (Exception e) { throw new IllegalArgumentException("Capacity (weight) must be a number."); }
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
