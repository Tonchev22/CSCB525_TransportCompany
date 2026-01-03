package bg.nbu.cscb525.ui;

import bg.nbu.cscb525.service.ReportsService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.Map;

public class ReportsController {

    private final ReportsService reportsService = new ReportsService();

    @FXML private Label totalTransportsLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label periodRevenueLabel;

    @FXML private TextField fromField;
    @FXML private TextField toField;

    @FXML private TextArea perDriverText;
    @FXML private TextArea revenuePerDriverText;

    @FXML
    public void initialize() {
        onRefresh();
    }

    @FXML
    private void onRefresh() {
        try {
            int cnt = reportsService.countTransports();
            double sum = reportsService.sumTransportPrices();

            totalTransportsLabel.setText(String.valueOf(cnt));
            totalRevenueLabel.setText(String.valueOf(sum));

            renderMaps();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    private void onCalculatePeriod() {
        try {
            String from = fromField.getText().trim();
            String to = toField.getText().trim();
            if (from.isEmpty() || to.isEmpty()) {
                throw new IllegalArgumentException("Both 'from' and 'to' are required.");
            }
            double rev = reportsService.revenueBetween(from, to);
            periodRevenueLabel.setText(String.valueOf(rev));
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void renderMaps() {
        Map<String, Integer> perDriver = reportsService.transportsPerDriver();
        StringBuilder a = new StringBuilder();
        perDriver.forEach((k, v) -> a.append(k).append(" -> ").append(v).append("\n"));
        perDriverText.setText(a.toString());

        Map<String, Double> revPerDriver = reportsService.revenuePerDriver();
        StringBuilder b = new StringBuilder();
        revPerDriver.forEach((k, v) -> b.append(k).append(" -> ").append(v).append("\n"));
        revenuePerDriverText.setText(b.toString());
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText("Operation failed");
        a.setContentText(msg);
        a.showAndWait();
    }
}
