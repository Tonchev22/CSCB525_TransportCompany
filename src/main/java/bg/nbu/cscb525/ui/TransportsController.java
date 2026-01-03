package bg.nbu.cscb525.ui;

import bg.nbu.cscb525.model.*;
import bg.nbu.cscb525.service.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.stage.FileChooser;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class TransportsController {

    private final TransportService transportService = new TransportService();
    private final CompanyService companyService = new CompanyService();
    private final ClientService clientService = new ClientService();
    private final VehicleService vehicleService = new VehicleService();
    private final EmployeeService employeeService = new EmployeeService();

    private final ObservableList<Transport> data = FXCollections.observableArrayList();

    private List<Company> companies = List.of();
    private List<Client> clients = List.of();
    private List<Vehicle> vehicles = List.of();
    private List<Employee> employees = List.of();

    private final Map<Integer, String> companyNameById = new HashMap<>();
    private final Map<Integer, String> clientNameById = new HashMap<>();
    private final Map<Integer, String> vehiclePlateById = new HashMap<>();
    private final Map<Integer, String> employeeNameById = new HashMap<>();

    @FXML private TextField destinationFilterField;

    @FXML private TableView<Transport> table;
    @FXML private TableColumn<Transport, Integer> colId;
    @FXML private TableColumn<Transport, String> colCompany;
    @FXML private TableColumn<Transport, String> colClient;
    @FXML private TableColumn<Transport, String> colVehicle;
    @FXML private TableColumn<Transport, String> colDriver;
    @FXML private TableColumn<Transport, String> colStart;
    @FXML private TableColumn<Transport, String> colEnd;
    @FXML private TableColumn<Transport, String> colDepart;
    @FXML private TableColumn<Transport, String> colArrive;
    @FXML private TableColumn<Transport, String> colCargoType;
    @FXML private TableColumn<Transport, Double> colCargoWeight;
    @FXML private TableColumn<Transport, Double> colPrice;
    @FXML private TableColumn<Transport, Boolean> colPaid;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colStart.setCellValueFactory(new PropertyValueFactory<>("startPoint"));
        colEnd.setCellValueFactory(new PropertyValueFactory<>("endPoint"));
        colDepart.setCellValueFactory(new PropertyValueFactory<>("departAt"));
        colArrive.setCellValueFactory(new PropertyValueFactory<>("arriveAt"));
        colCargoType.setCellValueFactory(new PropertyValueFactory<>("cargoType"));
        colCargoWeight.setCellValueFactory(new PropertyValueFactory<>("cargoWeight"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPaid.setCellValueFactory(new PropertyValueFactory<>("paid"));

        colPaid.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) setText(null);
                else setText(v ? "Yes" : "No");
            }
        });

        colCompany.setCellValueFactory(cell -> new SimpleStringProperty(companyNameById.getOrDefault(cell.getValue().getCompanyId(), "N/A")));
        colClient.setCellValueFactory(cell -> new SimpleStringProperty(clientNameById.getOrDefault(cell.getValue().getClientId(), "N/A")));
        colVehicle.setCellValueFactory(cell -> new SimpleStringProperty(vehiclePlateById.getOrDefault(cell.getValue().getVehicleId(), "N/A")));
        colDriver.setCellValueFactory(cell -> new SimpleStringProperty(employeeNameById.getOrDefault(cell.getValue().getDriverId(), "N/A")));

        table.setItems(data);

        reloadLookups();
        loadTransports();
    }

    @FXML
    private void onRefresh() {
        reloadLookups();
        loadTransports();
    }

    @FXML
    private void onAdd() {
        if (!readyForTransport()) return;

        Optional<Transport> input = showTransportDialog("Add Transport", null);
        if (input.isEmpty()) return;

        try {
            transportService.create(input.get());
            loadTransports();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onEdit() {
        Transport selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { showInfo("Select a transport first."); return; }
        if (!readyForTransport()) return;

        Optional<Transport> input = showTransportDialog("Edit Transport", selected);
        if (input.isEmpty()) return;

        try {
            transportService.update(input.get());
            loadTransports();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Transport selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { showInfo("Select a transport first."); return; }

        Alert c = new Alert(Alert.AlertType.CONFIRMATION);
        c.setTitle("Confirm Delete");
        c.setHeaderText("Delete transport?");
        c.setContentText("ID: " + selected.getId());
        if (c.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            transportService.delete(selected.getId());
            loadTransports();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onExport() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Export transports to CSV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        var file = fc.showSaveDialog(table.getScene().getWindow());
        if (file == null) return;

        try (BufferedWriter w = Files.newBufferedWriter(file.toPath())) {
            // header: id,company_id,client_id,vehicle_id,driver_id,start,end,depart,arrive,cargo_type,cargo_weight,price,is_paid
            w.write("id,company_id,client_id,vehicle_id,driver_id,start_point,end_point,depart_at,arrive_at,cargo_type,cargo_weight,price,is_paid");
            w.newLine();
            for (Transport t : data) {
                w.write(csv(t.getId()) + "," + t.getCompanyId() + "," + t.getClientId() + "," + t.getVehicleId() + "," + t.getDriverId() + ","
                        + csv(t.getStartPoint()) + "," + csv(t.getEndPoint()) + "," + csv(t.getDepartAt()) + "," + csv(t.getArriveAt()) + ","
                        + csv(t.getCargoType()) + "," + (t.getCargoWeight() == null ? "" : t.getCargoWeight()) + "," + t.getPrice() + "," + (t.isPaid() ? 1 : 0));
                w.newLine();
            }
            showInfo("Exported " + data.size() + " transports.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onImport() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Import transports from CSV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        var file = fc.showOpenDialog(table.getScene().getWindow());
        if (file == null) return;

        try (BufferedReader r = Files.newBufferedReader(file.toPath())) {
            String header = r.readLine(); // skip
            if (header == null) throw new IllegalArgumentException("Empty file.");

            int imported = 0;
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = splitCsv(line);
                // expects 13 columns
                if (p.length < 13) throw new IllegalArgumentException("Invalid CSV row: " + line);

                // id is ignored on import (we insert new)
                int companyId = Integer.parseInt(p[1]);
                int clientId = Integer.parseInt(p[2]);
                int vehicleId = Integer.parseInt(p[3]);
                int driverId = Integer.parseInt(p[4]);

                String start = p[5];
                String end = p[6];
                String depart = p[7];
                String arrive = p[8];
                String cargoType = p[9];

                Double cargoWeight = p[10].isBlank() ? null : Double.parseDouble(p[10]);
                double price = Double.parseDouble(p[11]);
                boolean paid = "1".equals(p[12].trim());

                Transport t = new Transport(null, companyId, clientId, vehicleId, driverId,
                        start, end, depart, arrive, cargoType, cargoWeight, price, paid);

                transportService.create(t);
                imported++;
            }

            reloadLookups();
            loadTransports();
            showInfo("Imported " + imported + " transports.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private boolean readyForTransport() {
        if (companies.isEmpty()) { showInfo("Add at least one company first."); return false; }
        if (clients.isEmpty()) { showInfo("Add at least one client first."); return false; }
        if (vehicles.isEmpty()) { showInfo("Add at least one vehicle first."); return false; }

        // Drivers: role == DRIVER
        boolean hasDriver = employees.stream().anyMatch(e -> "DRIVER".equalsIgnoreCase(e.getRole()));
        if (!hasDriver) { showInfo("Add at least one employee with role DRIVER first."); return false; }

        return true;
    }

    private void reloadLookups() {
        companies = companyService.getCompaniesOrderedByName();
        clients = clientService.getAll();
        vehicles = vehicleService.getAll();
        employees = employeeService.getAll();

        companyNameById.clear();
        clientNameById.clear();
        vehiclePlateById.clear();
        employeeNameById.clear();

        for (Company c : companies) companyNameById.put(c.getId(), c.getName());
        for (Client c : clients) clientNameById.put(c.getId(), c.getName());
        for (Vehicle v : vehicles) vehiclePlateById.put(v.getId(), v.getPlate());
        for (Employee e : employees) employeeNameById.put(e.getId(), e.getFullName());
    }

    private void loadTransports() {
        try {
            String filter = destinationFilterField == null ? null : destinationFilterField.getText();
            data.setAll(transportService.getAll(filter));
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private Optional<Transport> showTransportDialog(String title, Transport initial) {
        Dialog<Transport> d = new Dialog<>();
        d.setTitle(title);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Company> companyCombo = new ComboBox<>(FXCollections.observableArrayList(companies));
        companyCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Company c) { return c == null ? "" : c.getName(); }
            @Override public Company fromString(String s) { return null; }
        });

        ComboBox<Client> clientCombo = new ComboBox<>(FXCollections.observableArrayList(clients));
        clientCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Client c) { return c == null ? "" : c.getName(); }
            @Override public Client fromString(String s) { return null; }
        });

        ComboBox<Vehicle> vehicleCombo = new ComboBox<>(FXCollections.observableArrayList(vehicles));
        vehicleCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Vehicle v) { return v == null ? "" : v.getPlate(); }
            @Override public Vehicle fromString(String s) { return null; }
        });

        List<Employee> drivers = employees.stream()
                .filter(e -> "DRIVER".equalsIgnoreCase(e.getRole()))
                .collect(Collectors.toList());

        ComboBox<Employee> driverCombo = new ComboBox<>(FXCollections.observableArrayList(drivers));
        driverCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Employee e) { return e == null ? "" : e.getFullName(); }
            @Override public Employee fromString(String s) { return null; }
        });

        TextField startField = new TextField(initial == null ? "" : initial.getStartPoint());
        TextField endField = new TextField(initial == null ? "" : initial.getEndPoint());
        TextField departField = new TextField(initial == null ? "" : initial.getDepartAt());
        TextField arriveField = new TextField(initial == null ? "" : initial.getArriveAt());
        TextField cargoTypeField = new TextField(initial == null ? "CARGO" : initial.getCargoType());
        TextField cargoWeightField = new TextField(initial == null || initial.getCargoWeight() == null ? "" : String.valueOf(initial.getCargoWeight()));
        TextField priceField = new TextField(initial == null ? "0" : String.valueOf(initial.getPrice()));
        CheckBox paidCheck = new CheckBox("Paid");
        paidCheck.setSelected(initial != null && initial.isPaid());

        if (initial != null) {
            companyCombo.getSelectionModel().select(companies.stream().filter(c -> c.getId() == initial.getCompanyId()).findFirst().orElse(null));
            clientCombo.getSelectionModel().select(clients.stream().filter(c -> c.getId() == initial.getClientId()).findFirst().orElse(null));
            vehicleCombo.getSelectionModel().select(vehicles.stream().filter(v -> v.getId() == initial.getVehicleId()).findFirst().orElse(null));
            driverCombo.getSelectionModel().select(drivers.stream().filter(e -> e.getId().equals(initial.getDriverId())).findFirst().orElse(null));
        } else {
            companyCombo.getSelectionModel().selectFirst();
            clientCombo.getSelectionModel().selectFirst();
            vehicleCombo.getSelectionModel().selectFirst();
            driverCombo.getSelectionModel().selectFirst();
        }

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10);

        int r = 0;
        g.addRow(r++, new Label("Company:"), companyCombo);
        g.addRow(r++, new Label("Client:"), clientCombo);
        g.addRow(r++, new Label("Vehicle:"), vehicleCombo);
        g.addRow(r++, new Label("Driver:"), driverCombo);
        g.addRow(r++, new Label("Start:"), startField);
        g.addRow(r++, new Label("End:"), endField);
        g.addRow(r++, new Label("Depart at:"), departField);
        g.addRow(r++, new Label("Arrive at:"), arriveField);
        g.addRow(r++, new Label("Cargo type:"), cargoTypeField);
        g.addRow(r++, new Label("Cargo weight:"), cargoWeightField);
        g.addRow(r++, new Label("Price:"), priceField);
        g.addRow(r++, new Label(""), paidCheck);

        d.getDialogPane().setContent(g);

        d.setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;

            Company c = companyCombo.getSelectionModel().getSelectedItem();
            Client cl = clientCombo.getSelectionModel().getSelectedItem();
            Vehicle v = vehicleCombo.getSelectionModel().getSelectedItem();
            Employee dr = driverCombo.getSelectionModel().getSelectedItem();
            if (c == null || cl == null || v == null || dr == null) throw new IllegalArgumentException("Company/Client/Vehicle/Driver required.");

            Double w = cargoWeightField.getText().trim().isEmpty() ? null : Double.parseDouble(cargoWeightField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            Integer id = initial == null ? null : initial.getId();
            return new Transport(
                    id,
                    c.getId(),
                    cl.getId(),
                    v.getId(),
                    dr.getId(),
                    startField.getText(),
                    endField.getText(),
                    departField.getText(),
                    arriveField.getText(),
                    cargoTypeField.getText(),
                    w,
                    price,
                    paidCheck.isSelected()
            );
        });

        try {
            return d.showAndWait();
        } catch (Exception ex) {
            showError(ex.getMessage());
            return Optional.empty();
        }
    }

    private String csv(Object o) {
        String s = o == null ? "" : String.valueOf(o);
        // simple quote if contains comma
        if (s.contains(",") || s.contains("\"")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }

    private String[] splitCsv(String line) {
        // minimal CSV split supporting quotes
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQ = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQ) {
                if (ch == '\"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '\"') { cur.append('\"'); i++; }
                    else inQ = false;
                } else cur.append(ch);
            } else {
                if (ch == '\"') inQ = true;
                else if (ch == ',') { out.add(cur.toString()); cur.setLength(0); }
                else cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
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
