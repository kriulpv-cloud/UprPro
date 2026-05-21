package com.detask.controller;

import com.detask.dao.TaskDAO;
import com.detask.model.Task;
import com.detask.util.SessionContext;
import com.detask.util.WindowUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainBoardController implements Initializable {

    @FXML private Label teamNameLabel;
    @FXML private Label userInfoLabel;
    @FXML private FlowPane taskContainer;
    @FXML private Label noTasksLabel;

    private final TaskDAO taskDAO = new TaskDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (SessionContext.getCurrentTeam() != null) {
            teamNameLabel.setText(SessionContext.getCurrentTeam().getName());
        }
        if (SessionContext.getCurrentMember() != null) {
            userInfoLabel.setText(SessionContext.getCurrentMember().getEmail()
                    + " (" + SessionContext.getCurrentMember().getRole() + ")");
        }
        loadTasks();
    }

    public void loadTasks() {
        taskContainer.getChildren().clear();
        List<Task> tasks = taskDAO.findByTeam(SessionContext.getCurrentTeam().getId());
        if (tasks.isEmpty()) {
            noTasksLabel.setVisible(true);
        } else {
            noTasksLabel.setVisible(false);
            for (Task task : tasks) {
                taskContainer.getChildren().add(createTaskCard(task));
            }
        }
    }

    private VBox createTaskCard(Task task) {
        VBox card = new VBox(6);
        card.getStyleClass().add("task-card");
        card.setPrefWidth(260);
        card.setPadding(new Insets(12));

        Label nameLabel = new Label(task.getName());
        nameLabel.getStyleClass().add("task-card-title");
        nameLabel.setWrapText(true);

        Label descLabel = new Label(task.getDescription() != null ? task.getDescription() : "");
        descLabel.getStyleClass().add("task-card-desc");
        descLabel.setWrapText(true);

        Label createdLabel = new Label("Создано: " + (task.getCreationDate() != null ? task.getCreationDate().toString() : "—"));
        createdLabel.getStyleClass().add("task-card-meta");

        Label endLabel = new Label("Срок: " + (task.getEndDate() != null ? task.getEndDate().toString() : "—"));
        endLabel.getStyleClass().add("task-card-meta");

        Label assignerLabel = new Label("Исполнитель: " + (task.getAssigner() != null ? task.getAssigner() : "—"));
        assignerLabel.getStyleClass().add("task-card-meta");

        Label statusLabel = new Label(task.getStatusName() != null ? task.getStatusName() : "—");
        statusLabel.getStyleClass().add("task-status-badge");
        applyStatusStyle(statusLabel, task.getStatusName());

        card.getChildren().addAll(nameLabel, descLabel, createdLabel, endLabel, assignerLabel, statusLabel);
        return card;
    }

    private void applyStatusStyle(Label label, String status) {
        if (status == null) return;
        String lower = status.toLowerCase();
        String color;
        if (lower.equals("выполнено"))              color = "#6aaa64";
        else if (lower.equals("в работе"))          color = "#5b8dd9";
        else if (lower.equals("создано"))           color = "#b5a642";
        else if (lower.equals("требует анализа"))   color = "#d97b5b";
        else if (lower.equals("на проверке"))       color = "#9b59b6";
        else if (lower.equals("отложено"))          color = "#95a5a6";
        else                                        color = "#8a9a5b";
        label.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; "
                + "-fx-background-radius: 12; -fx-padding: 3 10 3 10;");
    }

    @FXML
    private void openCreateTask() throws Exception {
        openModal("/fxml/CreateTask.fxml", "Создать задачу");
    }

    @FXML
    private void openEditTask() throws Exception {
        openModal("/fxml/EditTask.fxml", "Редактировать задачу");
    }

    @FXML
    private void openAddMember() throws Exception {
        if (!SessionContext.isOwnerOrScrumMaster()) {
            showAlert("Доступ запрещён", "Добавлять участников может только Владелец продукта или Скрам-мастер.");
            return;
        }
        openModal("/fxml/AddMember.fxml", "Добавить участника");
    }

    @FXML
    private void openRemoveMember() throws Exception {
        if (!SessionContext.isOwnerOrScrumMaster()) {
            showAlert("Доступ запрещён", "Удалять участников может только Владелец продукта или Скрам-мастер.");
            return;
        }
        openModal("/fxml/RemoveMember.fxml", "Удалить участника");
    }

    @FXML
    private void openViewMembers() throws Exception {
        openModal("/fxml/ViewMembers.fxml", "Участники команды");
    }

    @FXML
    private void openReport() throws Exception {
        Stage owner = (Stage) teamNameLabel.getScene().getWindow();
        FXMLLoader loader = WindowUtil.openWindow("/fxml/Report.fxml", "Отчётность", true, owner);
    }

    @FXML
    private void logout() throws Exception {
        SessionContext.clear();
        WindowUtil.openWindow("/fxml/StartPage.fxml", "DeTask — Система управления проектами", false, null);
        closeWindow();
    }

    @FXML
    private void exitApp() {
        System.exit(0);
    }

    private void openModal(String fxmlPath, String title) throws Exception {
        Stage owner = (Stage) teamNameLabel.getScene().getWindow();
        FXMLLoader loader = WindowUtil.openWindow(fxmlPath, title, true, owner);
        Object controller = loader.getController();
        if (controller instanceof BoardRefreshable) {
            ((BoardRefreshable) controller).setBoardController(this);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) teamNameLabel.getScene().getWindow();
        stage.close();
    }
}
