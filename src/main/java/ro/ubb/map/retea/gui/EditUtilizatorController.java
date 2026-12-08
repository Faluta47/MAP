package ro.ubb.map.retea.gui;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.service.UtilizatorService;

/**
 * Controller of the window used both to add a user (the given user is {@code null}) and to edit one.
 * The id is never typed: it is generated on add and kept on edit.
 */
public class EditUtilizatorController {
    @FXML private TextField prenumeField;
    @FXML private TextField numeField;

    private UtilizatorService service;
    private Utilizator utilizator;

    /**
     * Gives the controller the service and the user to edit.
     *
     * @param service    the users service
     * @param utilizator the user to edit, or {@code null} to add a new one
     */
    public void setService(UtilizatorService service, Utilizator utilizator) {
        this.service = service;
        this.utilizator = utilizator;
        if (utilizator != null) {
            prenumeField.setText(utilizator.getPrenume());
            numeField.setText(utilizator.getNume());
        }
    }

    @FXML
    private void onSave() {
        String prenume = prenumeField.getText();
        String nume = numeField.getText();
        boolean saved = MessageAlert.runShowingErrors(prenumeField.getScene().getWindow(), () -> {
            if (utilizator == null) {
                service.adaugaUtilizator(prenume, nume);
            } else {
                service.modificaUtilizator(utilizator.getId(), prenume, nume);
            }
        });
        if (saved) {
            close();
        }
    }

    @FXML
    private void onCancel() {
        close();
    }

    private void close() {
        ((Stage) prenumeField.getScene().getWindow()).close();
    }
}
