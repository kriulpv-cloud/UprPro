package com.detask.controller;

import com.detask.dao.MemberDAO;
import com.detask.dao.StatusDAO;
import com.detask.dao.TaskDAO;
import com.detask.model.Member;
import com.detask.model.Status;
import com.detask.model.Task;
import com.detask.util.SessionContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CreateTaskController implements Initializable, BoardRefreshable {

    @FXML private TextField taskNameField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<String> assignerCombo;
    @FXML private DatePicker endDatePicker;
    @FXML private Label errorLabel;

    private final TaskDAO taskDAO = new TaskDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final StatusDAO statusDAO = new StatusDAO();
    private MainBoardController boardController;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        List<Member> members = memberDAO.findByTeam(SessionContext.getCurrentTeam().getId());
        List<String> emails = members.stream().map(Member::getEmail).collect(Collectors.toList());
        assignerCombo.setItems(FXCollections.observableArrayList(emails));
    }

    @Override
    public void setBoardController(MainBoardController controller) {
        this.boardController = controller;
    }

    @FXML
    private void createTask() {
        String name     = taskNameField.getText().trim();
        String desc     = descriptionArea.getText().trim();
        String assigner = assignerCombo.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (name.isEmpty()) {
            showError("Введите название задачи.");
            return;
        }
        if (assigner == null) {
            showError("Выберите исполнителя.");
            return;
        }

        Status createdStatus = statusDAO.findByName("Создано");
        int statusId = createdStatus != null ? createdStatus.getId() : 1;

        Task task = new Task();
        task.setName(name);
        task.setDescription(desc);
        task.setCreationDate(LocalDate.now());
        task.setEndDate(endDate);
        task.setAssigner(assigner);
        task.setStatusId(statusId);
        task.setTeamId(SessionContext.getCurrentTeam().getId());

        if (taskDAO.create(task)) {
            if (boardController != null) boardController.loadTasks();
            closeWindow();
        } else {
            showError("Ошибка при создании задачи. Попробуйте снова.");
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
        Stage stage = (Stage) taskNameField.getScene().getWindow();
        stage.close();
    }
}
