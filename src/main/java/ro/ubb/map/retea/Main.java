package ro.ubb.map.retea;

import ro.ubb.map.retea.domain.Prietenie;
import ro.ubb.map.retea.domain.Tuple;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.exceptions.ConfigException;
import ro.ubb.map.retea.exceptions.ValidationException;
import ro.ubb.map.retea.repository.LoadWarnings;
import ro.ubb.map.retea.repository.Repository;
import ro.ubb.map.retea.repository.factory.RepositoryFactory;
import ro.ubb.map.retea.service.PrietenieService;
import ro.ubb.map.retea.service.PrietenieServiceImpl;
import ro.ubb.map.retea.service.ReteaService;
import ro.ubb.map.retea.service.ReteaServiceImpl;
import ro.ubb.map.retea.service.UtilizatorService;
import ro.ubb.map.retea.service.UtilizatorServiceImpl;
import ro.ubb.map.retea.ui.ConsoleUI;
import ro.ubb.map.retea.ui.UI;
import ro.ubb.map.retea.validators.PrietenieValidator;
import ro.ubb.map.retea.validators.UtilizatorValidator;
import ro.ubb.map.retea.validators.Validator;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.Scanner;

/**
 * Entry point: loads the configuration, builds the objects (constructor Dependency Injection)
 * and starts the interface. It works only with the interface types.
 */
public class Main {
    private static final int MAX_LUNGIME_NUME = 30;
    private static final String PAGE_SIZE_KEY = "page.size";

    /**
     * Starts the application. A configuration error is shown as a message and ends the program.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        UI ui;
        try {
            ui = construiesteUI(incarcaConfig());
        } catch (ConfigException e) {
            System.out.println("Eroare de configurare: " + e.getMessage());
            return;
        }
        ui.run();
    }

    /**
     * Builds the users validator: the basic rules plus the maximum length of the last name. Shared by
     * the console and the graphical interface.
     *
     * @return the validator of the users
     */
    static Validator<Utilizator> utilizatorValidator() {
        // extra rule written as a lambda and chained to the existing validator (no new class)
        return new UtilizatorValidator().andThen(u -> {
            if (u.getNume().trim().length() > MAX_LUNGIME_NUME) {
                throw new ValidationException("Numele poate avea cel mult " + MAX_LUNGIME_NUME + " caractere.");
            }
        });
    }

    private static UI construiesteUI(Properties config) {
        int pageSize = citestePageSize(config);
        LoadWarnings warnings = new LoadWarnings();
        RepositoryFactory factory = new RepositoryFactory(config, warnings);

        Validator<Utilizator> utilizatorValidator = utilizatorValidator();
        Repository<Long, Utilizator> repoUtilizatori = factory.createUtilizatorRepository(utilizatorValidator);
        // the friendship validator checks that the users exist, so it receives the users repository
        Validator<Prietenie> prietenieValidator = new PrietenieValidator(repoUtilizatori);
        Repository<Tuple<Long, Long>, Prietenie> repoPrietenii = factory.createPrietenieRepository(prietenieValidator);

        UtilizatorService utilizatorService = new UtilizatorServiceImpl(repoUtilizatori, repoPrietenii);
        PrietenieService prietenieService = new PrietenieServiceImpl(repoUtilizatori, repoPrietenii);
        ReteaService reteaService = new ReteaServiceImpl(repoUtilizatori, repoPrietenii, warnings);
        return new ConsoleUI(utilizatorService, prietenieService, reteaService, new Scanner(System.in), pageSize);
    }

    /**
     * Reads the page size of the paged lists from the configuration.
     *
     * @param config the application configuration
     * @return the value of {@code page.size}, always positive
     * @throws ConfigException if {@code page.size} is missing, not a whole number or not positive
     */
    static int citestePageSize(Properties config) {
        String valoare = config.getProperty(PAGE_SIZE_KEY);
        if (valoare == null || valoare.trim().isEmpty()) {
            throw new ConfigException("Proprietatea '" + PAGE_SIZE_KEY + "' lipseste din configurare.");
        }
        try {
            int marime = Integer.parseInt(valoare.trim());
            if (marime <= 0) {
                throw new ConfigException(PAGE_SIZE_KEY + " trebuie sa fie un numar pozitiv, nu '" + valoare.trim() + "'.");
            }
            return marime;
        } catch (NumberFormatException e) {
            throw new ConfigException(PAGE_SIZE_KEY + " trebuie sa fie un numar intreg, nu '" + valoare.trim() + "'.", e);
        }
    }

    /**
     * Reads {@code config.properties} from the classpath.
     *
     * @return the application configuration
     * @throws ConfigException if the file is missing or cannot be read
     */
    static Properties incarcaConfig() {
        Properties config = new Properties();
        try (InputStream in = Main.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new ConfigException("config.properties nu exista in classpath.");
            }
            config.load(in);
        } catch (IOException e) {
            throw new ConfigException("Nu se poate citi config.properties.", e);
        }
        return config;
    }
}
