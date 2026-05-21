package com.detask.controller;

import com.detask.dao.MemberDAO;
import com.detask.model.Member;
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

public class RemoveMemberController implements Initializable, BoardRefreshable {

    @FXML private ComboBox<String> memberCombo;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;

    private final MemberDAO memberDAO = new MemberDAO();
    private MainBoardController boardController;
    private List<Member> members;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadMembers();
    }

    private void loadMembers() {
        String currentEmail = SessionContext.getCurrentMember().getEmail();
        members = memberDAO.findByTeam(SessionContext.getCurrentTeam().getId())
                .stream()
                .filter(m -> !m.getEmail().equals(currentEmail)) // can't remove yourself
                .collect(Collectors.toList());

        List<String> emails = members.stream().map(Member::getEmail).collect(Collectors.toList());
        memberCombo.setItems(FXCollections.observableArrayList(emails));
    }

    @Override
    public void setBoardController(MainBoardController controller) {
        this.boardController = controller;
    }

    @FXML
    private void removeMember() {
        String selectedEmail = memberCombo.getValue();
        if (selectedEmail == null) {
            showError("Выберите участника для удаления.");
            return;
        }

        Member member = members.stream()
                .filter(m -> m.getEmail().equals(selectedEmail))
                .findFirst().orElse(null);

        if (member == null) {
            showError("Участник не найден.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText(null);
        confirm.setContentText("Удалить участника " + selectedEmail + " из команды?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (memberDAO.delete(member.getId())) {
                    successLabel.setText("Участник " + selectedEmail + " удалён из команды.");
                    successLabel.setVisible(true);
                    errorLabel.setVisible(false);
                    loadMembers();
                } else {
                    showError("Ошибка при удалении участника.");
                }
            }
        });
    }

    @FXML
    private void cancel() {
        Stage stage = (Stage) memberCombo.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        successLabel.setVisible(false);
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
