package com.detask.controller;

import com.detask.util.WindowUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class StartPageController {

    @FXML private Button createTeamBtn;

    private Stage getStage() {
        return (Stage) createTeamBtn.getScene().getWindow();
    }

    @FXML
    private void openCreateTeam() throws Exception {
        getStage().toBack();
        WindowUtil.openWindow("/fxml/CreateTeam.fxml", "Создать команду", false, getStage());
    }

    @FXML
    private void openConnectTeam() throws Exception {
        getStage().toBack();
        WindowUtil.openWindow("/fxml/ConnectTeam.fxml", "Подключиться к команде", false, getStage());
    }

    @FXML
    private void openRegisterMember() throws Exception {
        getStage().toBack();
        WindowUtil.openWindow("/fxml/RegisterMember.fxml", "Регистрация участника", false, getStage());
    }

    @FXML
    private void exitApp() {
        System.exit(0);
    }
}
