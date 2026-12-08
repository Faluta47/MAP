package ro.ubb.map.retea;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ro.ubb.map.retea.domain.CererePrietenie;
import ro.ubb.map.retea.domain.Prietenie;
import ro.ubb.map.retea.domain.Tuple;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.exceptions.ConfigException;
import ro.ubb.map.retea.gui.MessageAlert;
import ro.ubb.map.retea.gui.UtilizatorController;
import ro.ubb.map.retea.repository.LoadWarnings;
import ro.ubb.map.retea.repository.Repository;
import ro.ubb.map.retea.repository.factory.RepositoryFactory;
import ro.ubb.map.retea.service.CererePrietenieService;
import ro.ubb.map.retea.service.CererePrietenieServiceImpl;
import ro.ubb.map.retea.service.PrietenieService;
import ro.ubb.map.retea.service.PrietenieServiceImpl;
import ro.ubb.map.retea.service.UtilizatorService;
import ro.ubb.map.retea.service.UtilizatorServiceImpl;
import ro.ubb.map.retea.validators.CererePrietenieValidator;
import ro.ubb.map.retea.validators.PrietenieValidator;
import ro.ubb.map.retea.validators.Validator;

import java.io.IOException;
import java.util.Properties;

/**
 * Entry point of the graphical interface. It builds the repositories (through the factory) and the
 * services, and gives the services to the controllers through setters. The controllers never see a
 * repository. The data must be in the database (repository.type=DATABASE): paging needs it.
 */
public class StartApplication extends Application {

    /**
     * Opens the main window with the users. A configuration error is shown in a dialog and ends the program.
     *
     * @param stage the primary stage
     * @throws IOException if the FXML of the main window cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        UtilizatorService utilizatorService;
        PrietenieService prietenieService;
        CererePrietenieService cererePrietenieService;
        int pageSize;
        try {
            Properties config = Main.incarcaConfig();
            pageSize = Main.citestePageSize(config);
            RepositoryFactory factory = new RepositoryFactory(config, new LoadWarnings());
            Repository<Long, Utilizator> repoUtilizatori = factory.createUtilizatorRepository(Main.utilizatorValidator());
            Validator<Prietenie> prietenieValidator = new PrietenieValidator(repoUtilizatori);
            Repository<Tuple<Long, Long>, Prietenie> repoPrietenii = factory.createPrietenieRepository(prietenieValidator);
            Repository<Long, CererePrietenie> repoCereri =
                    factory.createCererePrietenieRepository(new CererePrietenieValidator());
            utilizatorService = new UtilizatorServiceImpl(repoUtilizatori, repoPrietenii);
            prietenieService = new PrietenieServiceImpl(repoUtilizatori, repoPrietenii);
            cererePrietenieService =
                    new CererePrietenieServiceImpl(repoUtilizatori, repoPrietenii, repoCereri, prietenieService);
        } catch (ConfigException e) {
            MessageAlert.showErrorMessage(null, "Eroare de configurare", e.getMessage());
            Platform.exit();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ro/ubb/map/retea/gui/utilizatori-view.fxml"));
        stage.setScene(new Scene(loader.load(), 1000, 650));
        stage.setMinWidth(700);
        stage.setMinHeight(500);
        UtilizatorController controller = loader.getController();
        controller.setServices(utilizatorService, prietenieService, cererePrietenieService, pageSize);
        stage.setTitle("Retea sociala");
        // closing the main window closes the application
        stage.setOnHidden(e -> {
            controller.dispose();
            Platform.exit();
        });
        stage.show();
    }

    /**
     * Launches the graphical interface.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        launch(args);
    }
}
