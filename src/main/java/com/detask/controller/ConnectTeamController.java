package com.detask.controller;

import com.detask.dao.MemberDAO;
import com.detask.dao.TeamDAO;
import com.detask.model.Member;
import com.detask.model.Team;
import com.detask.util.SessionContext;
import com.detask.util.WindowUtil;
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

public class ConnectTeamController implements Initializable {

    @FXML private ComboBox<Team> teamCombo;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Label noTeamsLabel;

    private final TeamDAO teamDAO = new TeamDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        List<Team> teams = teamDAO.findAll();

        // Отображать название команды в списке
        teamCombo.setCellFactory(lv -> new ListCell<Team>() {
            @Override
            protected void updateItem(Team item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        teamCombo.setButtonCell(new ListCell<Team>() {
            @Override
            protected void updateItem(Team item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        if (teams.isEmpty()) {
            noTeamsLabel.setVisible(true);
            teamCombo.setDisable(true);
        } else {
            noTeamsLabel.setVisible(false);
            teamCombo.setItems(FXCollections.observableArrayList(teams));
        }
    }

    @FXML
    private void connect() throws Exception {
        Team selectedTeam = teamCombo.getValue();
        String email    = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (selectedTeam == null) {
            showError("Выберите команду из списка.");
            return;
        }
        if (email.isEmpty() || password.isEmpty()) {
            showError("Пожалуйста, заполните все поля.");
            return;
        }

        Member member = memberDAO.findByEmailAndTeam(email, selectedTeam.getId());
        if (member == null) {
            showError("Пользователь с такой почтой не найден в команде.");
            return;
        }
        if (!password.equals(member.getPassword())) {
            showError("Неверный пароль.");
            return;
        }

        SessionContext.setCurrentTeam(selectedTeam);
        SessionContext.setCurrentMember(member);

        WindowUtil.openResizableWindow("/fxml/MainBoard.fxml",
                "DeTask — " + selectedTeam.getName());
        closeWindow();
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

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void closeWindow() {
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.close();
        bringStartPageToFront();
    }
}
