package com.detask.controller;

import com.detask.dao.StatusDAO;
import com.detask.dao.TaskDAO;
import com.detask.model.Status;
import com.detask.model.Task;
import com.detask.util.SessionContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class EditTaskController implements Initializable, BoardRefreshable {

    @FXML private ComboBox<String> taskCombo;
    @FXML private ComboBox<String> statusCombo;
    @FXML private Label errorLabel;
    @FXML private Label infoLabel;

    private final TaskDAO taskDAO = new TaskDAO();
    private final StatusDAO statusDAO = new StatusDAO();
    private MainBoardController boardController;

    private List<Task> tasks;
    private List<Status> statuses;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        String currentEmail = SessionContext.getCurrentMember().getEmail();

        // Only show tasks assigned to current user
        tasks = taskDAO.findByTeam(SessionContext.getCurrentTeam().getId())
                .stream()
                .filter(t -> currentEmail.equals(t.getAssigner()))
                .collect(Collectors.toList());

        List<String> taskNames = tasks.stream().map(Task::getName).collect(Collectors.toList());
        taskCombo.setItems(FXCollections.observableArrayList(taskNames));

        statuses = statusDAO.findAll();
        List<String> statusNames = statuses.stream().map(Status::getName).collect(Collectors.toList());
        statusCombo.setItems(FXCollections.observableArrayList(statusNames));

        if (tasks.isEmpty()) {
            infoLabel.setText("У вас нет назначенных задач.");
            infoLabel.setVisible(true);
        }
    }

    @Override
    public void setBoardController(MainBoardController controller) {
        this.boardController = controller;
    }

    @FXML
    private void saveChanges() {
        String selectedTask   = taskCombo.getValue();
        String selectedStatus = statusCombo.getValue();

        if (selectedTask == null) {
            showError("Выберите задачу.");
            return;
        }
        if (selectedStatus == null) {
            showError("Выберите статус.");
            return;
        }

        Task task = tasks.stream()
                .filter(t -> t.getName().equals(selectedTask))
                .findFirst().orElse(null);
        Status status = statuses.stream()
                .filter(s -> s.getName().equals(selectedStatus))
                .findFirst().orElse(null);

        if (task == null || status == null) {
            showError("Ошибка выбора данных.");
            return;
        }

        if (taskDAO.updateStatus(task.getId(), status.getId())) {
            if (boardController != null) boardController.loadTasks();
            closeWindow();
        } else {
            showError("Ошибка при обновлении статуса.");
        }
    }

    @FXML
    private void cancel() {
        closeWindow();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void closeWindow() {
        Stage stage = (Stage) taskCombo.getScene().getWindow();
        stage.close();
    }
}
