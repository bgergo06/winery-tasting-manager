package hu.winery;

import hu.winery.domain.*;
import hu.winery.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WineryServiceTest {

    @TempDir
    Path tempDir;

    private WineryService service;
    private Path winesFile;
    private Path sessionsFile;

    @BeforeEach
    void setUp() throws WineryException {
        winesFile = tempDir.resolve("wines.json");
        sessionsFile = tempDir.resolve("sessions.json");
        service = new WineryService(winesFile, sessionsFile);
        service.initializeData();
    }

    @Test
    void testPolymorphicPricingCalculation() {
        Wine oakRed = new RedWine("R1", "Test Red", "Test Winery", 2020, 1000, 10, 12);
        Wine dryWhite = new WhiteWine("W1", "Test White", "Test Winery", 2022, 1000, 10, "Száraz");
        Wine tradSparkling = new SparklingWine("S1", "Test Sparkling", "Test Winery", 2021, 1000, 10, true);

        assertEquals(1300.0, oakRed.calculateEffectiveBasePrice());
        assertEquals(1000.0, dryWhite.calculateEffectiveBasePrice());
        assertEquals(1500.0, tradSparkling.calculateEffectiveBasePrice());
    }

    @Test
    void testStrategyPatternSwitchesPricing() throws WineryException {
        service.setPricingStrategy(new StandardPricingStrategy());
        TastingSession standardSession = service.registerTastingSession("Teszt Vendég", 2, List.of("W-101"));
        assertEquals(10920.0, standardSession.getTotalPriceFt());

        service.setPricingStrategy(new VipSommelierPricingStrategy());
        TastingSession vipSession = service.registerTastingSession("VIP Vendég", 2, List.of("W-101"));
        assertEquals(Math.round(5460.0 * 2 * 1.20), vipSession.getTotalPriceFt());
    }

    @Test
    void testInsufficientStockThrowsWineryException() {
        assertThrows(WineryException.class, () ->
                service.registerTastingSession("Nagy Csoport", 100, List.of("W-101"))
        );
    }

    @Test
    void testSortingByPriceAsc() {
        List<Wine> sorted = service.getWinesSortedByPriceAsc();
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertTrue(sorted.get(i).calculateEffectiveBasePrice() <= sorted.get(i + 1).calculateEffectiveBasePrice());
        }
    }

    @Test
    void testJsonPersistenceReloadsData() throws WineryException {
        service.addWine(new WhiteWine("W-999", "Új Rajnai Rizling", "Pannonhalma", 2023, 2500, 20, "Száraz"));
        service.saveAll();

        WineryService reloadedService = new WineryService(winesFile, sessionsFile);
        reloadedService.initializeData();

        assertTrue(reloadedService.findWineById("W-999").isPresent());
        assertEquals("Új Rajnai Rizling", reloadedService.findWineById("W-999").get().getName());
    }
}