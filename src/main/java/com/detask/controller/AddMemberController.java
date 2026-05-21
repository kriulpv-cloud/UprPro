package com.detask.controller;

import com.detask.dao.MemberDAO;
import com.detask.model.Member;
import com.detask.util.EmailService;
import com.detask.util.PasswordGenerator;
import com.detask.util.SessionContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class AddMemberController implements Initializable, BoardRefreshable {

    @FXML private TextField emailField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;

    private final MemberDAO memberDAO = new MemberDAO();
    private MainBoardController boardController;

    private static final List<String> ROLES = List.of(
            "Разработчик",
            "Тестировщик",
            "Дизайнер",
            "Аналитик",
            "Скрам-мастер",
            "Владелец продукта"
    );

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        roleCombo.setItems(FXCollections.observableArrayList(ROLES));
    }

    @Override
    public void setBoardController(MainBoardController controller) {
        this.boardController = controller;
    }

    @FXML
    private void addMember() {
        String email = emailField.getText().trim();
        String role  = roleCombo.getValue();

        if (email.isEmpty() || role == null) {
            showError("Пожалуйста, заполните все поля.");
            return;
        }
        if (!email.contains("@")) {
            showError("Введите корректный адрес электронной почты.");
            return;
        }

        int teamId = SessionContext.getCurrentTeam().getId();
        if (memberDAO.findByEmailAndTeam(email, teamId) != null) {
            showError("Участник с такой почтой уже состоит в команде.");
            return;
        }

        String password = PasswordGenerator.generate(10);
        Member member = new Member();
        member.setEmail(email);
        member.setName(email.split("@")[0]);
        member.setRole(role);
        member.setTeamId(teamId);
        member.setPassword(password);

        if (memberDAO.create(member)) {
            String teamName = SessionContext.getCurrentTeam().getName();
            new Thread(() -> EmailService.sendInvitation(email, teamName, password)).start();
            errorLabel.setVisible(false);
            successLabel.setText("Участник добавлен. Письмо с данными отправлено на " + email);
            successLabel.setVisible(true);
            emailField.clear();
            roleCombo.setValue(null);
        } else {
            showError("Ошибка при добавлении участника.");
        }
    }

    @FXML
    private void cancel() {
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        successLabel.setVisible(false);
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
