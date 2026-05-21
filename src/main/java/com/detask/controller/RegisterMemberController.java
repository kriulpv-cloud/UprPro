package com.detask.controller;

import com.detask.dao.MemberDAO;
import com.detask.dao.TeamDAO;
import com.detask.model.Member;
import com.detask.model.Team;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class RegisterMemberController implements Initializable {

    @FXML private ComboBox<Team> teamCombo;
    @FXML private TextField     nameField;
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label         errorLabel;
    @FXML private Label         successLabel;

    private final TeamDAO   teamDAO   = new TeamDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        List<Team> teams = teamDAO.findAll();

        teamCombo.setCellFactory(lv -> new ListCell<Team>() {
            @Override protected void updateItem(Team item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        teamCombo.setButtonCell(new ListCell<Team>() {
            @Override protected void updateItem(Team item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        teamCombo.setItems(FXCollections.observableArrayList(teams));
    }

    @FXML
    private void register() {
        hideMessages();

        Team   team     = teamCombo.getValue();
        String name     = nameField.getText().trim();
        String email    = emailField.getText().trim();
        String password = passwordField.getText();
        String confirm  = confirmPasswordField.getText();

        // Валидация
        if (team == null) {
            showError("Выберите команду.");
            return;
        }
        if (name.isEmpty()) {
            showError("Введите ваше имя.");
            return;
        }
        if (email.isEmpty() || !email.contains("@")) {
            showError("Введите корректный адрес электронной почты.");
            return;
        }
        if (password.length() < 4) {
            showError("Пароль должен содержать минимум 4 символа.");
            return;
        }
        if (!password.equals(confirm)) {
            showError("Пароли не совпадают.");
            return;
        }

        // Проверка что email ещё не занят в этой команде
        if (memberDAO.findByEmailAndTeam(email, team.getId()) != null) {
            showError("Участник с таким email уже зарегистрирован в этой команде.");
            return;
        }

        // Создаём участника с ролью «Разработчик» по умолчанию
        // (владелец команды может изменить роль через «Добавить участника»)
        Member member = new Member();
        member.setName(name);
        member.setEmail(email);
        member.setRole("Разработчик");
        member.setTeamId(team.getId());
        member.setPassword(password);

        if (memberDAO.create(member)) {
            showSuccess("Регистрация прошла успешно!\n"
                    + "Команда: " + team.getName() + "\n"
                    + "Войдите через «Подключиться к команде».");
            clearForm();
        } else {
            showError("Ошибка при регистрации. Возможно, этот email уже используется.");
        }
    }

    @FXML
    private void cancel() {
        bringStartPageToFront();
        closeWindow();
    }

    private void bringStartPageToFront() {
        for (javafx.stage.Window w : javafx.stage.Window.getWindows()) {
            if (w instanceof Stage) {
                Stage s = (Stage) w;
                if (s != (Stage) emailField.getScene().getWindow()) {
                    s.toFront();
                    break;
                }
            }
        }
    }

    private void clearForm() {
        nameField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        teamCombo.setValue(null);
    }

    private void showError(String msg) {
        successLabel.setVisible(false);
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void showSuccess(String msg) {
        errorLabel.setVisible(false);
        successLabel.setText(msg);
        successLabel.setVisible(true);
    }

    private void hideMessages() {
        errorLabel.setVisible(false);
        successLabel.setVisible(false);
    }

    private void closeWindow() {
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.close();
    }
}
