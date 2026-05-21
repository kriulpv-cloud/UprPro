package com.detask.controller;

import com.detask.dao.MemberDAO;
import com.detask.dao.TeamDAO;
import com.detask.model.Member;
import com.detask.model.Team;
import com.detask.util.EmailService;
import com.detask.util.PasswordGenerator;
import com.detask.util.SessionContext;
import com.detask.util.WindowUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CreateTeamController {

    @FXML private TextField teamNameField;
    @FXML private TextField emailField;
    @FXML private Label errorLabel;

    private final TeamDAO teamDAO = new TeamDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    @FXML
    private void createTeam() throws Exception {
        String teamName = teamNameField.getText().trim();
        String email    = emailField.getText().trim();

        if (teamName.isEmpty() || email.isEmpty()) {
            showError("Пожалуйста, заполните все поля.");
            return;
        }
        if (!email.contains("@")) {
            showError("Введите корректный адрес электронной почты.");
            return;
        }
        // Проверяем что email ещё не занят
        if (memberDAO.findByEmail(email) != null) {
            showError("Этот email уже зарегистрирован в системе.\nИспользуйте другой адрес или войдите в существующую команду.");
            return;
        }
        if (teamDAO.findByName(teamName) != null) {
            showError("Команда с таким названием уже существует.");
            return;
        }

        int teamId = teamDAO.create(teamName);
        if (teamId < 0) {
            showError("Ошибка при создании команды. Попробуйте снова.");
            return;
        }

        String password = PasswordGenerator.generate(10);
        Member owner = new Member();
        owner.setEmail(email);
        owner.setName(email.split("@")[0]);
        owner.setRole("Владелец продукта");
        owner.setTeamId(teamId);
        owner.setPassword(password);

        if (!memberDAO.create(owner)) {
            // Возможно email уже занят в другой команде — показываем понятную ошибку
            showError("Ошибка: этот email уже зарегистрирован в системе.\nИспользуйте другой адрес или войдите в существующую команду.");
            // Откатываем созданную команду
            try {
                java.sql.Connection conn = com.detask.db.DatabaseManager.getConnection();
                try (java.sql.PreparedStatement ps = conn.prepareStatement("DELETE FROM team WHERE id = ?")) {
                    ps.setInt(1, teamId);
                    ps.executeUpdate();
                }
            } catch (Exception ignored) {}
            return;
        }

        Team team = teamDAO.findById(teamId);
        SessionContext.setCurrentTeam(team);
        SessionContext.setCurrentMember(memberDAO.findByEmail(email));

        new Thread(() -> EmailService.sendRegistrationConfirmation(email, teamName)).start();

        // Открываем главную доску и закрываем это окно
        WindowUtil.openResizableWindow("/fxml/MainBoard.fxml",
                "DeTask — " + SessionContext.getCurrentTeam().getName());
        closeWindow();
    }

    @FXML
    private void cancel() {
        // При отмене возвращаем стартовое окно на передний план
        bringStartPageToFront();
        closeWindow();
    }

    private void bringStartPageToFront() {
        // Находим стартовое окно среди всех открытых Stage
        for (javafx.stage.Window w : javafx.stage.Window.getWindows()) {
            if (w instanceof Stage) {
                Stage s = (Stage) w;
                if (s != (Stage) teamNameField.getScene().getWindow()) {
                    s.toFront();
                    break;
                }
            }
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void closeWindow() {
        Stage stage = (Stage) teamNameField.getScene().getWindow();
        stage.close();
        // После закрытия возвращаем стартовое окно на передний план
        bringStartPageToFront();
    }
}
