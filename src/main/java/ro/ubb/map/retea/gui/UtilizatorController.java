package ro.ubb.map.retea.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.service.CererePrietenieService;
import ro.ubb.map.retea.service.PrietenieService;
import ro.ubb.map.retea.service.UtilizatorService;
import ro.ubb.map.retea.util.event.EntityChangeEvent;
import ro.ubb.map.retea.util.observer.Observer;

import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;

/**
 * Controller of the main window: the users in a paged table, with add, edit and delete, and the entry
 * point to the friends and requests window of the selected user. It is an {@link Observer} of the users
 * service and reloads the table after every change.
 */
public class UtilizatorController implements Observer<EntityChangeEvent<Utilizator>> {
    private static final String EDIT_VIEW = "/ro/ubb/map/retea/gui/edit-utilizator-view.fxml";
    private static final String FRIENDS_VIEW = "/ro/ubb/map/retea/gui/prieteni-cereri-view.fxml";

    @FXML private TableView<Utilizator> tableView;
    @FXML private TableColumn<Utilizator, Number> idColumn;
    @FXML private TableColumn<Utilizator, String> prenumeColumn;
    @FXML private TableColumn<Utilizator, String> numeColumn;
    @FXML private Label pageLabel;
    @FXML private Button previousButton;
    @FXML private Button nextButton;

    private final ObservableList<Utilizator> model = FXCollections.observableArrayList();
    private UtilizatorService utilizatorService;
    private PrietenieService prietenieService;
    private CererePrietenieService cererePrietenieService;
    private int pageSize;
    private Pager<Utilizator> pager;

    /**
     * Gives the controller what it needs and loads the first page. It is called by the application
     * right after the FXML was loaded.
     *
     * @param utilizatorService      the users service; this controller subscribes to it
     * @param prietenieService       the friendships service, handed to the friends window
     * @param cererePrietenieService the friend requests service, handed to the friends window
     * @param pageSize               the number of users on a page
     */
    public void setServices(UtilizatorService utilizatorService, PrietenieService prietenieService,
                            CererePrietenieService cererePrietenieService, int pageSize) {
        this.utilizatorService = utilizatorService;
        this.prietenieService = prietenieService;
        this.cererePrietenieService = cererePrietenieService;
        this.pageSize = pageSize;
        this.pager = new Pager<>(pageSize,
                p -> utilizatorService.getUtilizatoriPage(p.getPageNumber(), p.getPageSize()));
        utilizatorService.addObserver(this);
        reload(pager::reload);
    }

    /** Stops observing the service; call it when the window is closed. */
    public void dispose() {
        utilizatorService.removeObserver(this);
    }

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().getId()));
        prenumeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrenume()));
        numeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNume()));
        tableView.setItems(model);
    }

    /** Reloads the table when a user was added, updated or deleted. */
    @Override
    public void update(EntityChangeEvent<Utilizator> event) {
        reload(pager::reload);
    }

    @FXML
    private void onPrevious() {
        reload(pager::previous);
    }

    @FXML
    private void onNext() {
        reload(pager::next);
    }

    @FXML
    private void onAdd() {
        openEditWindow(null, "Adauga utilizator");
    }

    @FXML
    private void onEdit() {
        Utilizator selected = selectedUser();
        if (selected != null) {
            openEditWindow(selected, "Modifica utilizator");
        }
    }

    @FXML
    private void onDelete() {
        Utilizator selected = selectedUser();
        if (selected != null && MessageAlert.confirm(window(),
                "Stergi utilizatorul " + selected.getPrenume() + " " + selected.getNume()
                        + " si prieteniile lui?")) {
            MessageAlert.runShowingErrors(window(), () -> utilizatorService.stergeUtilizator(selected.getId()));
        }
    }

    @FXML
    private void onOpenFriends() {
        Utilizator selected = selectedUser();
        if (selected == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FRIENDS_VIEW));
            Stage stage = newWindow(loader, "Prieteni si cereri", 1000, 650, 700, 500);
            PrieteniCereriController controller = loader.getController();
            controller.setServices(selected, utilizatorService, prietenieService, cererePrietenieService, pageSize);
            stage.setOnHidden(e -> controller.dispose());
            stage.show();
        } catch (IOException e) {
            showWindowError(e);
        }
    }

    private void openEditWindow(Utilizator utilizator, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(EDIT_VIEW));
            Stage stage = newWindow(loader, title, 450, 350, 400, 300);
            stage.initModality(Modality.WINDOW_MODAL);
            EditUtilizatorController controller = loader.getController();
            controller.setService(utilizatorService, utilizator);
            stage.showAndWait();
        } catch (IOException e) {
            showWindowError(e);
        }
    }

    private void showWindowError(IOException e) {
        MessageAlert.showErrorMessage(window(), "Eroare de interfata", "Fereastra nu poate fi deschisa: " + e.getMessage());
    }

    private Stage newWindow(FXMLLoader loader, String title, double width, double height, double minWidth,
                             double minHeight) throws IOException {
        Stage stage = new Stage();
        stage.setScene(new Scene(loader.load(), width, height));
        stage.setMinWidth(minWidth);
        stage.setMinHeight(minHeight);
        stage.setTitle(title);
        stage.initOwner(window());
        return stage;
    }

    /** Runs a page load and shows its result; the buttons and the label follow the pager. */
    private void reload(Supplier<List<Utilizator>> load) {
        MessageAlert.runShowingErrors(window(), () -> model.setAll(load.get()));
        pageLabel.setText(pager.label());
        previousButton.setDisable(!pager.hasPrevious());
        nextButton.setDisable(!pager.hasNext());
    }

    private Utilizator selectedUser() {
        Utilizator selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(window(), "Nicio selectie", "Selecteaza un utilizator din tabel.");
        }
        return selected;
    }

    private Window window() {
        return tableView.getScene() == null ? null : tableView.getScene().getWindow();
    }
}
