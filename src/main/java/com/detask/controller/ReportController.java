package com.detask.controller;

import com.detask.dao.ReportDAO;
import com.detask.model.ReportEntry;
import com.detask.util.SessionContext;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ReportController implements Initializable {

    @FXML private TableView<ReportEntry> reportTable;
    @FXML private TableColumn<ReportEntry, String> emailColumn;
    @FXML private TableColumn<ReportEntry, String> roleColumn;
    @FXML private TableColumn<ReportEntry, Integer> resolvedColumn;
    @FXML private TableColumn<ReportEntry, Integer> inProgressColumn;
    @FXML private BarChart<String, Number> reportChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    private final ReportDAO reportDAO = new ReportDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        emailColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMemberEmail()));
        roleColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMemberRole()));
        resolvedColumn.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getResolvedTasks()).asObject());
        inProgressColumn.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getInProgressTasks()).asObject());

        List<ReportEntry> entries = reportDAO.getReportForTeam(SessionContext.getCurrentTeam().getId());
        reportTable.setItems(FXCollections.observableArrayList(entries));

        buildChart(entries);
    }

    private void buildChart(List<ReportEntry> entries) {
        xAxis.setLabel("Участник (роль)");
        yAxis.setLabel("Задачи");

        XYChart.Series<String, Number> resolvedSeries   = new XYChart.Series<>();
        resolvedSeries.setName("Выполнено");

        XYChart.Series<String, Number> inProgressSeries = new XYChart.Series<>();
        inProgressSeries.setName("В работе");

        for (ReportEntry e : entries) {
            String label = e.getMemberEmail() + "\n(" + e.getMemberRole() + ")";
            resolvedSeries.getData().add(new XYChart.Data<>(label, e.getResolvedTasks()));
            inProgressSeries.getData().add(new XYChart.Data<>(label, e.getInProgressTasks()));
        }

        reportChart.getData().clear();
        reportChart.getData().addAll(resolvedSeries, inProgressSeries);
    }

    @FXML
    private void close() {
        Stage stage = (Stage) reportTable.getScene().getWindow();
        stage.close();
    }
}
