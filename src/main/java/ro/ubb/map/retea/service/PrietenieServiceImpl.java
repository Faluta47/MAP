package ro.ubb.map.retea.service;

import ro.ubb.map.retea.domain.Prietenie;
import ro.ubb.map.retea.domain.Tuple;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.exceptions.EntityNotFoundException;
import ro.ubb.map.retea.exceptions.ServiceException;
import ro.ubb.map.retea.exceptions.ValidationException;
import ro.ubb.map.retea.repository.FriendsPagingRepository;
import ro.ubb.map.retea.repository.Repository;
import ro.ubb.map.retea.util.event.EntityChangeEvent;
import ro.ubb.map.retea.util.event.EntityChangeEventType;
import ro.ubb.map.retea.util.observer.ObservableImpl;
import ro.ubb.map.retea.util.paging.Page;
import ro.ubb.map.retea.util.paging.Pageable;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link PrietenieService}.
 */
public class PrietenieServiceImpl extends ObservableImpl<EntityChangeEvent<Prietenie>>
        implements PrietenieService {
    private Repository<Long, Utilizator> repoUtilizatori;
    private Repository<Tuple<Long, Long>, Prietenie> repoPrietenii;

    /**
     * Creates the service.
     *
     * @param repoUtilizatori the users repository
     * @param repoPrietenii   the friendships repository
     */
    public PrietenieServiceImpl(Repository<Long, Utilizator> repoUtilizatori,
                            Repository<Tuple<Long, Long>, Prietenie> repoPrietenii) {
        this.repoUtilizatori = repoUtilizatori;
        this.repoPrietenii = repoPrietenii;
    }

    /** {@inheritDoc} */
    @Override
    public Prietenie adaugaPrietenie(Long id1, Long id2) {
        if (id1 == null || id2 == null) {
            throw new ValidationException("Id-urile utilizatorilor nu pot fi null.");
        }
        verificaExista(id1);
        verificaExista(id2);
        Prietenie p = new Prietenie(id1, id2);
        repoPrietenii.save(p).ifPresent(existenta -> {
            throw new ServiceException("Prietenia exista deja.");
        });
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.ADD, p));
        return p;
    }

    /** {@inheritDoc} */
    @Override
    public Prietenie stergePrietenie(Long id1, Long id2) {
        if (id1 == null || id2 == null) {
            throw new ValidationException("Id-urile utilizatorilor nu pot fi null.");
        }
        Prietenie stearsa = repoPrietenii.delete(new Prietenie(id1, id2).getId())
                .orElseThrow(() -> new EntityNotFoundException("Prietenia " + id1 + " - " + id2 + " nu exista."));
        notifyObservers(new EntityChangeEvent<>(EntityChangeEventType.DELETE, stearsa));
        return stearsa;
    }

    /** {@inheritDoc} */
    @Override
    public List<Prietenie> getPrietenii() {
        return repoPrietenii.stream().collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     * The arguments are checked first, then the user, then the repository type.
     */
    @Override
    public Page<Utilizator> getPrieteniPage(Long userId, int pageNumber, int pageSize) {
        Pageable pageable = new Pageable(pageNumber, pageSize);
        if (userId == null) {
            throw new ValidationException("Id-ul utilizatorului nu poate fi null.");
        }
        verificaExista(userId);
        if (repoPrietenii instanceof FriendsPagingRepository paging) {
            return paging.findFriendsOnPage(userId, pageable);
        }
        throw new UnsupportedOperationException("Paginarea este disponibila doar pentru repository.type=DATABASE.");
    }

    private void verificaExista(Long id) {
        repoUtilizatori.findOne(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilizatorul " + id + " nu exista."));
    }
}
