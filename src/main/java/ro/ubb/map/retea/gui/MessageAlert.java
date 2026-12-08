package ro.ubb.map.retea.gui;

import javafx.scene.control.Alert;
import javafx.scene.layout.Region;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;
import ro.ubb.map.retea.exceptions.EntityNotFoundException;
import ro.ubb.map.retea.exceptions.RepositoryException;
import ro.ubb.map.retea.exceptions.ServiceException;
import ro.ubb.map.retea.exceptions.ValidationException;

/**
 * The dialogs of the application. Errors are shown with a header that depends on the kind of error and
 * the message of the exception, never with a stack trace.
 */
public final class MessageAlert {
    private MessageAlert() {
    }

    /**
     * Shows an information dialog.
     *
     * @param owner   the window that owns the dialog; may be null
     * @param header  the header text
     * @param message the message
     */
    public static void showMessage(Window owner, String header, String message) {
        show(owner, Alert.AlertType.INFORMATION, header, message).showAndWait();
    }

    /**
     * Shows an error dialog.
     *
     * @param owner   the window that owns the dialog; may be null
     * @param header  the header text
     * @param message the message
     */
    public static void showErrorMessage(Window owner, String header, String message) {
        show(owner, Alert.AlertType.ERROR, header, message).showAndWait();
    }

    /**
     * Asks the user to confirm an action.
     *
     * @param owner   the window that owns the dialog; may be null
     * @param message the question
     * @return true if the user chose Yes
     */
    public static boolean confirm(Window owner, String message) {
        Alert alert = show(owner, Alert.AlertType.CONFIRMATION, "Confirmare", message);
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /**
     * Runs an action of a window and shows, in a dialog, the errors that the application can throw.
     * It is the single place where the controllers handle these exceptions.
     *
     * @param owner  the window that owns the error dialogs; may be null
     * @param action the action to run
     * @return true if the action finished without an error
     */
    public static boolean runShowingErrors(Window owner, Runnable action) {
        try {
            action.run();
            return true;
        } catch (ValidationException e) {
            showErrorMessage(owner, "Date invalide", e.getMessage());
        } catch (EntityNotFoundException e) {
            showErrorMessage(owner, "Negasit", e.getMessage());
        } catch (ServiceException e) {
            showErrorMessage(owner, "Operatie refuzata", e.getMessage());
        } catch (RepositoryException e) {
            showErrorMessage(owner, "Eroare de baza de date", e.getMessage());
        } catch (IllegalArgumentException e) {
            showErrorMessage(owner, "Argument invalid", e.getMessage());
        }
        return false;
    }

    private static Alert show(Window owner, Alert.AlertType type, String header, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(header);
        // long messages wrap and the dialog grows to fit them
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.getDialogPane().setMinWidth(420);
        if (owner != null) {
            alert.initOwner(owner);
        }
        return alert;
    }
}
