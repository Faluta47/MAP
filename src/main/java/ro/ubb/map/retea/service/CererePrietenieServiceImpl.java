package ro.ubb.map.retea.service;

import ro.ubb.map.retea.domain.CererePrietenie;
import ro.ubb.map.retea.domain.Prietenie;
import ro.ubb.map.retea.domain.StatusCerere;
import ro.ubb.map.retea.domain.Tuple;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.exceptions.EntityNotFoundException;
import ro.ubb.map.retea.exceptions.ServiceException;
import ro.ubb.map.retea.exceptions.ValidationException;
import ro.ubb.map.retea.repository.Repository;
import ro.ubb.map.retea.util.event.EntityChangeEvent;
import ro.ubb.map.retea.util.event.EntityChangeEventType;
import ro.ubb.map.retea.util.observer.ObservableImpl;
import ro.ubb.map.retea.validators.CererePrietenieValidator;

import java.util.Comparator;
import java.util.List;

/**
 * Default implementation of {@link CererePrietenieService}.
 */
public class CererePrietenieServiceImpl extends ObservableImpl<EntityChangeEvent<CererePrietenie>>
        implements CererePrietenieService {
    private final Repository<Long, Utilizator> repoUtilizatori;
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenii;
    private final Repository<Long, CererePrietenie> repoCereri;
    private final PrietenieService prietenieService;

    /**
     * Creates the service.
     *
     * @param repoUtilizatori  the users repository
     * @param repoPrietenii    the friendships repository (to find out whether two users are friends)
     * @param repoCereri       the friend requests repository
     * @param prietenieService the service that saves the friendship when a request is approved
     */
    public CererePrietenieServiceImpl(Repository<Long, Utilizator> repoUtilizatori,
                                      Repository<Tuple<Long, Long>, Prietenie> repoPrietenii,
                                      Repository<Long, CererePrietenie> repoCereri,
                                      PrietenieService prietenieService) {
        this.repoUtilizatori = repoUtilizatori;
        this.repoPrietenii = repoPrietenii;
        this.repoCereri = repoCereri;
        this.prietenieService = prietenieService;
    }

    /** {@inheritDoc} */
    @Override
    public CererePrietenie trimiteCerere(Long from, Long to) {
        CererePrietenie cerere = new CererePrietenie(from, to);
        // the validator rejects null ids and a request to oneself; it is run here so that these errors
        // come before the lookups below
        new CererePrietenieValidator().validate(cerere);
        verificaExista(from);
        verificaExista(to);
        if (repoPrietenii.findOne(new Prietenie(from, to).getId()).isPresent()) {
            throw new ServiceException("Utilizatorii " + from + " si " + to + " sunt deja prieteni.");
        }
        if (existaCerereInAsteptare(from, to)) {
            throw new ServiceException("Exista deja o cerere in asteptare intre utilizatorii " + from + " si " + to + ".");
        }
        repoCereri.save(cerere).ifPresent(existenta -> {
            throw new ServiceException("Cererea " + existenta.getId() + " exista deja.");
        });
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.ADD, cerere));
        return cerere;
    }

    /** {@inheritDoc} */
    @Override
    public CererePrietenie raspunde(Long idCerere, Long idUser, boolean accepta) {
        if (idCerere == null || idUser == null) {
            throw new ValidationException("Id-urile nu pot fi null.");
        }
        CererePrietenie cerere = repoCereri.findOne(idCerere)
                .orElseThrow(() -> new EntityNotFoundException("Cererea " + idCerere + " nu exista."));
        if (!cerere.getTo().equals(idUser)) {
            throw new ServiceException("Doar destinatarul cererii poate raspunde.");
        }
        if (cerere.getStatus() != StatusCerere.PENDING) {
            throw new ServiceException("Cererea a primit deja raspuns (" + cerere.getStatus() + ").");
        }
        if (accepta) {
            prietenieService.adaugaPrietenie(cerere.getFrom(), cerere.getTo());
        }
        CererePrietenie veche = new CererePrietenie(cerere.getFrom(), cerere.getTo(), cerere.getStatus(),
                cerere.getDate());
        veche.setId(cerere.getId());
        cerere.setStatus(accepta ? StatusCerere.APPROVED : StatusCerere.REJECTED);
        repoCereri.update(cerere).ifPresent(negasita -> {
            throw new EntityNotFoundException("Cererea " + idCerere + " nu exista.");
        });
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.UPDATE, cerere, veche));
        return cerere;
    }

    /** {@inheritDoc} */
    @Override
    public List<CererePrietenie> getCereriPrimite(Long idUser) {
        if (idUser == null) {
            throw new ValidationException("Id-ul utilizatorului nu poate fi null.");
        }
        verificaExista(idUser);
        return repoCereri.findAll(c -> c.getTo().equals(idUser)).stream()
                .sorted(Comparator.comparing(CererePrietenie::getId))
                .toList();
    }

    private boolean existaCerereInAsteptare(Long a, Long b) {
        return repoCereri.stream().anyMatch(c -> c.getStatus() == StatusCerere.PENDING
                && ((c.getFrom().equals(a) && c.getTo().equals(b)) || (c.getFrom().equals(b) && c.getTo().equals(a))));
    }

    private void verificaExista(Long id) {
        repoUtilizatori.findOne(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul " + id + " nu exista."));
    }
}
