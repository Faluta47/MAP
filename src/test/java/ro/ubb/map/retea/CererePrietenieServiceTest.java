package ro.ubb.map.retea;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.ubb.map.retea.domain.CererePrietenie;
import ro.ubb.map.retea.domain.Prietenie;
import ro.ubb.map.retea.domain.StatusCerere;
import ro.ubb.map.retea.domain.Tuple;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.exceptions.EntityNotFoundException;
import ro.ubb.map.retea.exceptions.ServiceException;
import ro.ubb.map.retea.exceptions.ValidationException;
import ro.ubb.map.retea.repository.IdGenerator;
import ro.ubb.map.retea.repository.memory.InMemoryRepository;
import ro.ubb.map.retea.service.CererePrietenieService;
import ro.ubb.map.retea.service.CererePrietenieServiceImpl;
import ro.ubb.map.retea.service.PrietenieService;
import ro.ubb.map.retea.service.PrietenieServiceImpl;
import ro.ubb.map.retea.service.UtilizatorService;
import ro.ubb.map.retea.service.UtilizatorServiceImpl;
import ro.ubb.map.retea.util.event.EntityChangeEvent;
import ro.ubb.map.retea.util.event.EntityChangeEventType;
import ro.ubb.map.retea.validators.CererePrietenieValidator;
import ro.ubb.map.retea.validators.PrietenieValidator;
import ro.ubb.map.retea.validators.UtilizatorValidator;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** The rules of the friend requests (B3), on in-memory repositories. */
class CererePrietenieServiceTest {
    private PrietenieService prietenieService;
    private CererePrietenieService service;
    private UtilizatorService utilizatorService;
    private final List<EntityChangeEvent<CererePrietenie>> events = new ArrayList<>();

    @BeforeEach
    void setUp() {
        InMemoryRepository<Long, Utilizator> repoU =
                new InMemoryRepository<>(new UtilizatorValidator(), IdGenerator.maxPlusOne());
        InMemoryRepository<Tuple<Long, Long>, Prietenie> repoP =
                new InMemoryRepository<>(new PrietenieValidator(repoU));
        InMemoryRepository<Long, CererePrietenie> repoC =
                new InMemoryRepository<>(new CererePrietenieValidator(), IdGenerator.maxPlusOne());
        utilizatorService = new UtilizatorServiceImpl(repoU, repoP);
        prietenieService = new PrietenieServiceImpl(repoU, repoP);
        service = new CererePrietenieServiceImpl(repoU, repoP, repoC, prietenieService);
        service.addObserver(events::add);
        utilizatorService.adaugaUtilizator("A", "A");
        utilizatorService.adaugaUtilizator("B", "B");
        utilizatorService.adaugaUtilizator("C", "C");
    }

    @Test
    void sendCreatesPendingRequestAndNotifies() {
        CererePrietenie c = service.trimiteCerere(1L, 2L);
        assertEquals(StatusCerere.PENDING, c.getStatus());
        assertEquals(1L, c.getId());
        assertEquals(1, events.size());
        assertEquals(EntityChangeEventType.ADD, events.get(0).getType());
        assertTrue(prietenieService.getPrietenii().isEmpty());
    }

    @Test
    void sendToSelfIsRejected() {
        assertThrows(ValidationException.class, () -> service.trimiteCerere(1L, 1L));
    }

    @Test
    void sendToMissingUserIsRejected() {
        assertThrows(EntityNotFoundException.class, () -> service.trimiteCerere(1L, 99L));
    }

    @Test
    void sendToExistingFriendIsRejected() {
        prietenieService.adaugaPrietenie(1L, 2L);
        assertThrows(ServiceException.class, () -> service.trimiteCerere(2L, 1L));
    }

    @Test
    void secondPendingRequestInEitherDirectionIsRejected() {
        service.trimiteCerere(1L, 2L);
        assertThrows(ServiceException.class, () -> service.trimiteCerere(1L, 2L));
        assertThrows(ServiceException.class, () -> service.trimiteCerere(2L, 1L));
    }

    @Test
    void newRequestIsAllowedAfterTheOldOneWasRejected() {
        service.raspunde(service.trimiteCerere(1L, 2L).getId(), 2L, false);
        assertEquals(StatusCerere.PENDING, service.trimiteCerere(1L, 2L).getStatus());
    }

    @Test
    void approveSavesFriendship() {
        CererePrietenie c = service.trimiteCerere(1L, 2L);
        CererePrietenie raspuns = service.raspunde(c.getId(), 2L, true);
        assertEquals(StatusCerere.APPROVED, raspuns.getStatus());
        assertEquals(1, prietenieService.getPrietenii().size());
        assertEquals(EntityChangeEventType.UPDATE, events.get(1).getType());
    }

    @Test
    void rejectDoesNotSaveFriendship() {
        CererePrietenie c = service.trimiteCerere(1L, 2L);
        assertEquals(StatusCerere.REJECTED, service.raspunde(c.getId(), 2L, false).getStatus());
        assertTrue(prietenieService.getPrietenii().isEmpty());
    }

    @Test
    void onlyTheReceiverCanAnswer() {
        CererePrietenie c = service.trimiteCerere(1L, 2L);
        assertThrows(ServiceException.class, () -> service.raspunde(c.getId(), 1L, true));
        assertThrows(ServiceException.class, () -> service.raspunde(c.getId(), 3L, true));
        assertEquals(StatusCerere.PENDING, service.getCereriPrimite(2L).get(0).getStatus());
    }

    @Test
    void aRequestIsAnsweredOnlyOnce() {
        CererePrietenie c = service.trimiteCerere(1L, 2L);
        service.raspunde(c.getId(), 2L, false);
        assertThrows(ServiceException.class, () -> service.raspunde(c.getId(), 2L, true));
        assertTrue(prietenieService.getPrietenii().isEmpty());
    }

    @Test
    void answeringMissingRequestFails() {
        assertThrows(EntityNotFoundException.class, () -> service.raspunde(99L, 2L, true));
        assertThrows(ValidationException.class, () -> service.raspunde(null, 2L, true));
    }

    @Test
    void receivedRequestsAreOnlyThoseOfTheUser() {
        service.trimiteCerere(1L, 2L);
        service.trimiteCerere(3L, 2L);
        service.trimiteCerere(1L, 3L);
        assertEquals(2, service.getCereriPrimite(2L).size());
        assertEquals(1, service.getCereriPrimite(3L).size());
        assertThrows(EntityNotFoundException.class, () -> service.getCereriPrimite(99L));
    }
}
