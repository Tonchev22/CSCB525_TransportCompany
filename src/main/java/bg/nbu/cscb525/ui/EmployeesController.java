package bg.nbu.cscb525.ui;

import bg.nbu.cscb525.model.Company;
import bg.nbu.cscb525.model.Employee;
import bg.nbu.cscb525.model.Qualification;
import bg.nbu.cscb525.service.CompanyService;
import bg.nbu.cscb525.service.EmployeeService;
import bg.nbu.cscb525.service.QualificationService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.util.*;
import java.util.stream.Collectors;

public class EmployeesController {

    private final EmployeeService employeeService = new EmployeeService();
    private final CompanyService companyService = new CompanyService();
    private final QualificationService qualificationService = new QualificationService();

    private final ObservableList<Employee> data = FXCollections.observableArrayList();

    private final Map<Integer, String> companyNameById = new HashMap<>();
    private final Map<Integer, String> employeeQualificationsTextByEmployeeId = new HashMap<>();
    private List<Company> companiesCache = List.of();
    private List<Qualification> qualificationsCache = List.of();

    @FXML private ComboBox<Qualification> qualificationFilterCombo;
    @FXML private ComboBox<String> salarySortCombo;

    @FXML private TableView<Employee> table;
    @FXML private TableColumn<Employee, Integer> colId;
    @FXML private TableColumn<Employee, String> colCompany;
    @FXML private TableColumn<Employee, String> colFullName;
    @FXML private TableColumn<Employee, String> colRole;
    @FXML private TableColumn<Employee, Double> colSalary;
    @FXML private TableColumn<Employee, String> colQualifications;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colSalary.setCellValueFactory(new PropertyValueFactory<>("salary"));

        colCompany.setCellValueFactory(cell -> {
            Employee e = cell.getValue();
            return new SimpleStringProperty(companyNameById.getOrDefault(e.getCompanyId(), "N/A"));
        });

        colQualifications.setCellValueFactory(cell -> {
            Employee e = cell.getValue();
            return new SimpleStringProperty(employeeQualificationsTextByEmployeeId.getOrDefault(e.getId(), ""));
        });

        table.setItems(data);

        qualificationFilterCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Qualification q) { return q == null ? "" : q.getName(); }
            @Override public Qualification fromString(String s) { return null; }
        });

        salarySortCombo.setItems(FXCollections.observableArrayList("None", "Salary ASC", "Salary DESC"));
        salarySortCombo.getSelectionModel().selectFirst();

        qualificationFilterCombo.setOnAction(e -> onRefresh());
        salarySortCombo.setOnAction(e -> onRefresh());

        reloadCompanies();
        reloadQualifications();
        loadEmployees();
    }

    @FXML
    private void onRefresh() {
        reloadCompanies();
        reloadQualifications();
        loadEmployees();
    }

    @FXML
    private void onAdd() {
        if (companiesCache.isEmpty()) { showInfo("Add at least one company first."); return; }

        Optional<EmployeeInput> input = showEmployeeDialog("Add Employee", null);
        if (input.isEmpty()) return;

        try {
            EmployeeInput i = input.get();
            Employee e = employeeService.create(i.companyId(), i.fullName(), i.role(), i.salary());

            List<Integer> qIds = qualificationService.ensureQualificationsFromCommaSeparated(i.qualificationsCsv());
            employeeService.setQualificationIds(e.getId(), qIds);

            loadEmployees();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onEdit() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { showInfo("Select an employee first."); return; }

        Optional<EmployeeInput> input = showEmployeeDialog("Edit Employee", selected);
        if (input.isEmpty()) return;

        try {
            EmployeeInput i = input.get();
            employeeService.update(selected.getId(), i.companyId(), i.fullName(), i.role(), i.salary());

            List<Integer> qIds = qualificationService.ensureQualificationsFromCommaSeparated(i.qualificationsCsv());
            employeeService.setQualificationIds(selected.getId(), qIds);

            loadEmployees();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { showInfo("Select an employee first."); return; }

        Alert c = new Alert(Alert.AlertType.CONFIRMATION);
        c.setTitle("Confirm Delete");
        c.setHeaderText("Delete employee?");
        c.setContentText(selected.getFullName());
        if (c.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            employeeService.delete(selected.getId());
            loadEmployees();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void reloadCompanies() {
        companiesCache = companyService.getCompaniesOrderedByName();
        companyNameById.clear();
        for (Company c : companiesCache) companyNameById.put(c.getId(), c.getName());
    }

    private void reloadQualifications() {
        qualificationsCache = qualificationService.getAll();

        // Filter combo: първа опция "All"
        ObservableList<Qualification> items = FXCollections.observableArrayList();
        items.add(null);
        items.addAll(qualificationsCache);
        qualificationFilterCombo.setItems(items);

        if (qualificationFilterCombo.getSelectionModel().getSelectedIndex() < 0) {
            qualificationFilterCombo.getSelectionModel().selectFirst();
        }
    }

    private void loadEmployees() {
        try {
            List<Employee> all = employeeService.getAll();

            // Cache qualifications text per employee
            employeeQualificationsTextByEmployeeId.clear();
            for (Employee e : all) {
                List<String> names = employeeService.getQualificationNames(e.getId());
                employeeQualificationsTextByEmployeeId.put(e.getId(), String.join(", ", names));
            }

            // Filter by qualification (if selected)
            Qualification selectedQ = qualificationFilterCombo.getSelectionModel().getSelectedItem();
            if (selectedQ != null) {
                String qName = selectedQ.getName();
                all = all.stream()
                        .filter(emp -> employeeQualificationsTextByEmployeeId.getOrDefault(emp.getId(), "").contains(qName))
                        .collect(Collectors.toList());
            }

            // Sort by salary
            String sort = salarySortCombo.getSelectionModel().getSelectedItem();
            if ("Salary ASC".equals(sort)) all.sort(Comparator.comparingDouble(Employee::getSalary));
            else if ("Salary DESC".equals(sort)) all.sort((a, b) -> Double.compare(b.getSalary(), a.getSalary()));

            data.setAll(all);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private record EmployeeInput(int companyId, String fullName, String role, double salary, String qualificationsCsv) {}

    private Optional<EmployeeInput> showEmployeeDialog(String title, Employee initial) {
        Dialog<EmployeeInput> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Company> companyCombo = new ComboBox<>(FXCollections.observableArrayList(companiesCache));
        companyCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Company c) { return c == null ? "" : c.getName(); }
            @Override public Company fromString(String s) { return null; }
        });

        TextField nameField = new TextField(initial == null ? "" : initial.getFullName());
        TextField roleField = new TextField(initial == null ? "DRIVER" : initial.getRole());
        TextField salaryField = new TextField(initial == null ? "0" : String.valueOf(initial.getSalary()));

        String initialQuals = "";
        if (initial != null) initialQuals = employeeQualificationsTextByEmployeeId.getOrDefault(initial.getId(), "");
        TextField qualsField = new TextField(initialQuals);
        qualsField.setPromptText("comma-separated, e.g. ADR, BUS_12+");

        if (initial != null) {
            Company match = companiesCache.stream().filter(c -> c.getId() == initial.getCompanyId()).findFirst().orElse(null);
            companyCombo.getSelectionModel().select(match);
        } else {
            companyCombo.getSelectionModel().selectFirst();
        }

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);

        grid.addRow(0, new Label("Company:"), companyCombo);
        grid.addRow(1, new Label("Full name:"), nameField);
        grid.addRow(2, new Label("Role:"), roleField);
        grid.addRow(3, new Label("Salary:"), salaryField);
        grid.addRow(4, new Label("Qualifications:"), qualsField);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;

            Company c = companyCombo.getSelectionModel().getSelectedItem();
            if (c == null) throw new IllegalArgumentException("Company is required.");

            double salary;
            try { salary = Double.parseDouble(salaryField.getText().trim()); }
            catch (Exception e) { throw new IllegalArgumentException("Salary must be a number."); }

            return new EmployeeInput(
                    c.getId(),
                    nameField.getText(),
                    roleField.getText(),
                    salary,
                    qualsField.getText()
            );
        });

        try {
            return dialog.showAndWait();
        } catch (Exception ex) {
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