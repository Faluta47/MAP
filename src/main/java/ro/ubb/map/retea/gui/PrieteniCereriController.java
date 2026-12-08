package ro.ubb.map.retea.gui;

import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;
import ro.ubb.map.retea.domain.CererePrietenie;
import ro.ubb.map.retea.domain.Prietenie;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.service.CererePrietenieService;
import ro.ubb.map.retea.service.PrietenieService;
import ro.ubb.map.retea.service.UtilizatorService;
import ro.ubb.map.retea.util.event.EntityChangeEvent;
import ro.ubb.map.retea.util.event.EntityChangeEventType;
import ro.ubb.map.retea.util.observer.Observer;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Controller of the window of the current user: the friends (paged), the received friend requests with
 * accept and reject, and the sending of a new request. It observes the users, friendships and requests
 * services and reloads everything after any change, so two windows of two users stay in step.
 */
public class PrieteniCereriController {
    @FXML private Label titleLabel;
    @FXML private TableView<Utilizator> friendsTable;
    @FXML private TableColumn<Utilizator, Number> friendIdColumn;
    @FXML private TableColumn<Utilizator, String> friendPrenumeColumn;
    @FXML private TableColumn<Utilizator, String> friendNumeColumn;
    @FXML private Label pageLabel;
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private TableView<CererePrietenie> requestsTable;
    @FXML private TableColumn<CererePrietenie, String> requestFromColumn;
    @FXML private TableColumn<CererePrietenie, String> requestDateColumn;
    @FXML private TableColumn<CererePrietenie, String> requestStatusColumn;
    @FXML private ComboBox<Utilizator> targetBox;

    private final ObservableList<Utilizator> friends = FXCollections.observableArrayList();
    private final ObservableList<CererePrietenie> requests = FXCollections.observableArrayList();
    private final Observer<EntityChangeEvent<Utilizator>> utilizatorObserver = this::onUtilizatorChanged;
    private final Observer<EntityChangeEvent<Prietenie>> prietenieObserver = event -> reloadAll();
    private final Observer<EntityChangeEvent<CererePrietenie>> cerereObserver = event -> reloadAll();
    private Map<Long, String> numeDupaId = Map.of();

    private Utilizator current;
    private UtilizatorService utilizatorService;
    private PrietenieService prietenieService;
    private CererePrietenieService cererePrietenieService;
    private Pager<Utilizator> pager;

    /**
     * Gives the controller what it needs, subscribes it to the services and loads the data. It is called
     * by the application right after the FXML was loaded.
     *
     * @param current                the user selected in the main window, the current user of this window
     * @param utilizatorService      the users service
     * @param prietenieService       the friendships service
     * @param cererePrietenieService the friend requests service
     * @param pageSize               the number of friends on a page
     */
    public void setServices(Utilizator current, UtilizatorService utilizatorService,
                            PrietenieService prietenieService, CererePrietenieService cererePrietenieService,
                            int pageSize) {
        this.current = current;
        this.utilizatorService = utilizatorService;
        this.prietenieService = prietenieService;
        this.cererePrietenieService = cererePrietenieService;
        this.pager = new Pager<>(pageSize,
                p -> prietenieService.getPrieteniPage(current.getId(), p.getPageNumber(), p.getPageSize()));
        titleLabel.setText("Utilizator curent: " + numeComplet(current) + " (id " + current.getId() + ")");
        utilizatorService.addObserver(utilizatorObserver);
        prietenieService.addObserver(prietenieObserver);
        cererePrietenieService.addObserver(cerereObserver);
        reload(pager::reload);
    }

    /** Stops observing the services; call it when the window is closed. */
    public void dispose() {
        utilizatorService.removeObserver(utilizatorObserver);
        prietenieService.removeObserver(prietenieObserver);
        cererePrietenieService.removeObserver(cerereObserver);
    }

    @FXML
    private void initialize() {
        friendIdColumn.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().getId()));
        friendPrenumeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrenume()));
        friendNumeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNume()));
        friendsTable.setItems(friends);
        requestFromColumn.setCellValueFactory(
                c -> new SimpleStringProperty(numeDupaId.getOrDefault(c.getValue().getFrom(), "?")));
        requestDateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().toString()));
        requestStatusColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        requestsTable.setItems(requests);
        targetBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Utilizator u) {
                return u == null ? "" : numeComplet(u) + " (id " + u.getId() + ")";
            }

            @Override
            public Utilizator fromString(String text) {
                return null;
            }
        });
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
    private void onAccept() {
        answer(true);
    }

    @FXML
    private void onReject() {
        answer(false);
    }

    @FXML
    private void onSend() {
        Utilizator target = targetBox.getValue();
        if (target == null) {
            MessageAlert.showErrorMessage(window(), "Nicio selectie", "Alege utilizatorul caruia ii trimiti cererea.");
            return;
        }
        if (MessageAlert.runShowingErrors(window(),
                () -> cererePrietenieService.trimiteCerere(current.getId(), target.getId()))) {
            MessageAlert.showMessage(window(), "Cerere trimisa",
                    "Cererea catre " + numeComplet(target) + " este in asteptare.");
        }
    }

    private void answer(boolean accept) {
        CererePrietenie selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(window(), "Nicio selectie", "Selecteaza o cerere din tabel.");
            return;
        }
        MessageAlert.runShowingErrors(window(),
                () -> cererePrietenieService.raspunde(selected.getId(), current.getId(), accept));
    }

    /** A deleted current user closes the window; any other change of a user may change the names shown. */
    private void onUtilizatorChanged(EntityChangeEvent<Utilizator> event) {
        if (event.getType() == EntityChangeEventType.DELETE && event.getData().getId().equals(current.getId())) {
            ((Stage) window()).close();
        } else {
            reloadAll();
        }
    }

    private void reloadAll() {
        reload(pager::reload);
    }

    /** Reloads the friends page, the received requests and the users of the combo box. */
    private void reload(Supplier<List<Utilizator>> loadFriends) {
        MessageAlert.runShowingErrors(window(), () -> {
            List<Utilizator> all = utilizatorService.getUtilizatori();
            numeDupaId = all.stream().collect(Collectors.toMap(Utilizator::getId, PrieteniCereriController::numeComplet));
            friends.setAll(loadFriends.get());
            requests.setAll(cererePrietenieService.getCereriPrimite(current.getId()));
            targetBox.getItems().setAll(all.stream().filter(u -> !u.getId().equals(current.getId())).toList());
            requestsTable.refresh();
        });
        pageLabel.setText(pager.label());
        previousButton.setDisable(!pager.hasPrevious());
        nextButton.setDisable(!pager.hasNext());
    }

    private static String numeComplet(Utilizator u) {
        return u.getPrenume() + " " + u.getNume();
    }

    private Window window() {
        return friendsTable.getScene() == null ? null : friendsTable.getScene().getWindow();
    }
}
