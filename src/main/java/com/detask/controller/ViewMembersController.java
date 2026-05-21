package com.detask.controller;

import com.detask.dao.MemberDAO;
import com.detask.model.Member;
import com.detask.util.SessionContext;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ViewMembersController implements Initializable {

    @FXML private TableView<Member> membersTable;
    @FXML private TableColumn<Member, String> emailColumn;
    @FXML private TableColumn<Member, String> roleColumn;

    private final MemberDAO memberDAO = new MemberDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        emailColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        roleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole()));

        List<Member> members = memberDAO.findByTeam(SessionContext.getCurrentTeam().getId());
        membersTable.setItems(FXCollections.observableArrayList(members));
    }

    @FXML
    private void close() {
        Stage stage = (Stage) membersTable.getScene().getWindow();
        stage.close();
    }
}
