package ro.ubb.map.retea;

import org.junit.jupiter.api.Test;
import ro.ubb.map.retea.domain.Prietenie;
import ro.ubb.map.retea.domain.Tuple;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.exceptions.ConfigException;
import ro.ubb.map.retea.exceptions.EntityNotFoundException;
import ro.ubb.map.retea.repository.FriendsPagingRepository;
import ro.ubb.map.retea.repository.IdGenerator;
import ro.ubb.map.retea.repository.PagingRepository;
import ro.ubb.map.retea.repository.memory.InMemoryRepository;
import ro.ubb.map.retea.service.PrietenieService;
import ro.ubb.map.retea.service.PrietenieServiceImpl;
import ro.ubb.map.retea.service.UtilizatorService;
import ro.ubb.map.retea.service.UtilizatorServiceImpl;
import ro.ubb.map.retea.util.paging.Page;
import ro.ubb.map.retea.util.paging.Pageable;
import ro.ubb.map.retea.validators.PrietenieValidator;
import ro.ubb.map.retea.validators.UtilizatorValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests for the paging classes, the paging services (with fake repositories) and the page.size setting. */
class PagingTest {

    /** Users repository in memory that also pages (the paging is simulated on the list, only for tests). */
    private static class FakePagingUtilizatori extends InMemoryRepository<Long, Utilizator>
            implements PagingRepository<Long, Utilizator> {
        FakePagingUtilizatori() {
            super(new UtilizatorValidator(), IdGenerator.maxPlusOne());
        }

        @Override
        public Page<Utilizator> findAllOnPage(Pageable pageable) {
            List<Utilizator> toti = stream().collect(Collectors.toList());
            List<Utilizator> pagina = toti.stream().skip(pageable.getOffset()).limit(pageable.getPageSize())
                    .collect(Collectors.toList());
            return new Page<>(pagina, toti.size());
        }
    }

    /** Friendships repository in memory that also pages the friends (simulated, only for tests). */
    private static class FakePagingPrietenii extends InMemoryRepository<Tuple<Long, Long>, Prietenie>
            implements FriendsPagingRepository {
        private final List<Utilizator> prieteni = new ArrayList<>();

        FakePagingPrietenii(InMemoryRepository<Long, Utilizator> repoU) {
            super(new PrietenieValidator(repoU));
        }

        @Override
        public Page<Utilizator> findFriendsOnPage(Long userId, Pageable pageable) {
            List<Utilizator> pagina = prieteni.stream().skip(pageable.getOffset()).limit(pageable.getPageSize())
                    .collect(Collectors.toList());
            return new Page<>(pagina, prieteni.size());
        }
    }

    private static FakePagingUtilizatori cuUtilizatori(int cati) {
        FakePagingUtilizatori repo = new FakePagingUtilizatori();
        IntStream.rangeClosed(1, cati).forEach(i -> repo.save(new Utilizator("P" + i, "N" + i)));
        return repo;
    }

    // ---- Pageable ----

    @Test
    void pageableValidDaOffsetCorect() {
        Pageable p = new Pageable(2, 3);
        assertEquals(2, p.getPageNumber());
        assertEquals(3, p.getPageSize());
        assertEquals(6L, p.getOffset());
    }

    @Test
    void pageableRespingeValoriInvalide() {
        assertThrows(IllegalArgumentException.class, () -> new Pageable(-1, 3));
        assertThrows(IllegalArgumentException.class, () -> new Pageable(0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Pageable(0, -5));
    }

    @Test
    void pageableOffsetNuDepasesteIntul() {
        assertEquals((long) Integer.MAX_VALUE * 10, new Pageable(Integer.MAX_VALUE, 10).getOffset());
    }

    // ---- Page ----

    @Test
    void pageNumaraPaginile() {
        assertEquals(4, new Page<>(List.of(), 10).getTotalPages(3));
        assertEquals(3, new Page<>(List.of(), 9).getTotalPages(3));
        assertEquals(1, new Page<>(List.of(), 1).getTotalPages(3));
        assertEquals(0, new Page<>(List.of(), 0).getTotalPages(3));
        assertThrows(IllegalArgumentException.class, () -> new Page<>(List.of(), 5).getTotalPages(0));
    }

    @Test
    void pageTineOCopieAListei() {
        List<String> sursa = new ArrayList<>(List.of("a", "b"));
        Page<String> page = new Page<>(sursa, 2);
        sursa.clear();
        assertEquals(List.of("a", "b"), page.getElementsOnPage());
        assertThrows(UnsupportedOperationException.class, () -> page.getElementsOnPage().add("c"));
        assertThrows(IllegalArgumentException.class, () -> new Page<>(null, 0));
        assertThrows(IllegalArgumentException.class, () -> new Page<>(List.of(), -1));
    }

    // ---- UtilizatorService ----

    @Test
    void serviciuPagineazaUtilizatorii() {
        UtilizatorService service = new UtilizatorServiceImpl(cuUtilizatori(10), new InMemoryRepository<>(p -> { }));
        Page<Utilizator> ultima = service.getUtilizatoriPage(3, 3);
        assertEquals(1, ultima.getElementsOnPage().size());
        assertEquals(10, ultima.getTotalNumberOfElements());
        assertEquals(4, ultima.getTotalPages(3));
        assertEquals(List.of(1L, 2L, 3L), service.getUtilizatoriPage(0, 3).getElementsOnPage().stream()
                .map(Utilizator::getId).collect(Collectors.toList()));
    }

    @Test
    void paginaDupaUltimaEGoalaFaraExceptieCuTotalulReal() {
        UtilizatorService service = new UtilizatorServiceImpl(cuUtilizatori(10), new InMemoryRepository<>(p -> { }));
        Page<Utilizator> dupa = service.getUtilizatoriPage(50, 3);
        assertTrue(dupa.getElementsOnPage().isEmpty());
        assertEquals(10, dupa.getTotalNumberOfElements());
    }

    @Test
    void totalulSeActualizeazaDupaAdaugareSiStergere() {
        FakePagingUtilizatori repo = cuUtilizatori(9);
        UtilizatorService service = new UtilizatorServiceImpl(repo, new InMemoryRepository<>(p -> { }));
        assertEquals(3, service.getUtilizatoriPage(0, 3).getTotalPages(3));
        Utilizator nou = service.adaugaUtilizator("Nou", "Nou");
        assertEquals(4, service.getUtilizatoriPage(0, 3).getTotalPages(3));
        service.stergeUtilizator(nou.getId());
        assertEquals(3, service.getUtilizatoriPage(0, 3).getTotalPages(3));
    }

    @Test
    void serviciuRespingeValoriInvalideDePagina() {
        UtilizatorService service = new UtilizatorServiceImpl(cuUtilizatori(2), new InMemoryRepository<>(p -> { }));
        assertThrows(IllegalArgumentException.class, () -> service.getUtilizatoriPage(-1, 3));
        assertThrows(IllegalArgumentException.class, () -> service.getUtilizatoriPage(0, 0));
    }

    @Test
    void faraRepositoryPaginabilUtilizatoriiDauUnsupportedOperation() {
        UtilizatorService service = new UtilizatorServiceImpl(
                new InMemoryRepository<>(new UtilizatorValidator(), IdGenerator.maxPlusOne()),
                new InMemoryRepository<>(p -> { }));
        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class,
                () -> service.getUtilizatoriPage(0, 3));
        assertTrue(e.getMessage().contains("repository.type=DATABASE"));
    }

    // ---- PrietenieService ----

    @Test
    void serviciuPagineazaPrietenii() {
        FakePagingUtilizatori repoU = cuUtilizatori(5);
        FakePagingPrietenii repoP = new FakePagingPrietenii(repoU);
        repoP.prieteni.addAll(repoU.stream().skip(1).collect(Collectors.toList()));
        PrietenieService service = new PrietenieServiceImpl(repoU, repoP);
        Page<Utilizator> pagina = service.getPrieteniPage(1L, 1, 3);
        assertEquals(1, pagina.getElementsOnPage().size());
        assertEquals(4, pagina.getTotalNumberOfElements());
        assertTrue(service.getPrieteniPage(1L, 9, 3).getElementsOnPage().isEmpty());
    }

    @Test
    void utilizatorFaraPrieteniDaPaginaGoala() {
        FakePagingUtilizatori repoU = cuUtilizatori(2);
        PrietenieService service = new PrietenieServiceImpl(repoU, new FakePagingPrietenii(repoU));
        Page<Utilizator> pagina = service.getPrieteniPage(2L, 0, 3);
        assertTrue(pagina.getElementsOnPage().isEmpty());
        assertEquals(0, pagina.getTotalPages(3));
    }

    @Test
    void utilizatorInexistentLaPrieteniDaEntityNotFound() {
        FakePagingUtilizatori repoU = cuUtilizatori(2);
        PrietenieService service = new PrietenieServiceImpl(repoU, new FakePagingPrietenii(repoU));
        assertThrows(EntityNotFoundException.class, () -> service.getPrieteniPage(99L, 0, 3));
    }

    @Test
    void prieteniiRespingValoriInvalide() {
        FakePagingUtilizatori repoU = cuUtilizatori(2);
        PrietenieService service = new PrietenieServiceImpl(repoU, new FakePagingPrietenii(repoU));
        assertThrows(IllegalArgumentException.class, () -> service.getPrieteniPage(1L, -1, 3));
        assertThrows(IllegalArgumentException.class, () -> service.getPrieteniPage(1L, 0, 0));
    }

    @Test
    void faraRepositoryPaginabilPrieteniiDauUnsupportedOperation() {
        FakePagingUtilizatori repoU = cuUtilizatori(2);
        PrietenieService service = new PrietenieServiceImpl(repoU, new InMemoryRepository<>(new PrietenieValidator(repoU)));
        assertThrows(UnsupportedOperationException.class, () -> service.getPrieteniPage(1L, 0, 3));
    }

    // ---- page.size ----

    private static Properties cuPageSize(String valoare) {
        Properties p = new Properties();
        if (valoare != null) {
            p.setProperty("page.size", valoare);
        }
        return p;
    }

    @Test
    void pageSizeValidEstePreluat() {
        assertEquals(3, Main.citestePageSize(cuPageSize("3")));
        assertEquals(5, Main.citestePageSize(cuPageSize(" 5 ")));
    }

    @Test
    void pageSizeInvalidDaConfigException() {
        ConfigException lipsa = assertThrows(ConfigException.class, () -> Main.citestePageSize(cuPageSize(null)));
        assertTrue(lipsa.getMessage().contains("page.size"));
        assertThrows(ConfigException.class, () -> Main.citestePageSize(cuPageSize("")));
        assertThrows(ConfigException.class, () -> Main.citestePageSize(cuPageSize("abc")));
        assertThrows(ConfigException.class, () -> Main.citestePageSize(cuPageSize("2.5")));
        assertThrows(ConfigException.class, () -> Main.citestePageSize(cuPageSize("0")));
        assertThrows(ConfigException.class, () -> Main.citestePageSize(cuPageSize("-2")));
    }
}
