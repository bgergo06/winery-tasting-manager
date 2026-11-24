package hu.winery.service;

import hu.winery.domain.*;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class WineryService {
    private final List<Wine> wines;
    private final List<TastingSession> sessions;
    private final JsonStorageService storageService;
    private final Path winesFilePath;
    private final Path sessionsFilePath;
    private PricingStrategy pricingStrategy;

    public WineryService(Path winesFilePath, Path sessionsFilePath) {
        this.wines = new ArrayList<>();
        this.sessions = new ArrayList<>();
        this.storageService = new JsonStorageService();
        this.winesFilePath = winesFilePath;
        this.sessionsFilePath = sessionsFilePath;
        this.pricingStrategy = new StandardPricingStrategy();
    }

    public void initializeData() throws WineryException {
        List<Wine> loadedWines = storageService.loadWines(winesFilePath);
        List<TastingSession> loadedSessions = storageService.loadSessions(sessionsFilePath);

        if (loadedWines.isEmpty()) {
            seedDefaultWines();
            saveAll();
        } else {
            wines.clear();
            wines.addAll(loadedWines);
        }

        sessions.clear();
        sessions.addAll(loadedSessions);
    }

    private void seedDefaultWines() {
        wines.add(new RedWine("W-101", "Villányi Franc Prémium", 2019, 14.5, 4200, 24, "Tölgyfahordó (24 hónap)", "Magas"));
        wines.add(new RedWine("W-102", "Szekszárdi Bikavér Reserve", 2020, 14.0, 3500, 18, "Barrique hordó", "Közepes"));
        wines.add(new WhiteWine("W-201", "Tokaji Furmint Dűlőszelektált", 2022, 13.0, 2900, 30, "Száraz", "Acéltartály"));
        wines.add(new WhiteWine("W-202", "Badacsonyi Olaszrizling", 2023, 12.5, 2200, 40, "Száraz", "Ászokhordó"));
        wines.add(new SparklingWine("W-301", "Etyeki Méthode Traditionnelle Brut", 2021, 12.0, 3800, 15, "Brut", 5.8));
    }

    public void addWine(Wine wine) throws WineryException {
        if (findWineById(wine.getId()).isPresent()) {
            throw new WineryException("Már létezik bor ezzel az azonosítóval: " + wine.getId());
        }
        wines.add(wine);
    }

    public Optional<Wine> findWineById(String id) {
        return wines.stream()
                .filter(w -> w.getId().equalsIgnoreCase(id.trim()))
                .findFirst();
    }

    public List<Wine> getAllWines() {
        return Collections.unmodifiableList(wines);
    }

    public List<Wine> getWinesSortedByPriceAsc() {
        return wines.stream()
                .sorted(Comparator.comparingDouble(Wine::calculateEffectiveBasePrice))
                .collect(Collectors.toList());
    }

    public List<Wine> getWinesSortedByVintageDesc() {
        return wines.stream()
                .sorted(Comparator.comparingInt(Wine::getVintage).reversed())
                .collect(Collectors.toList());
    }

    public List<Wine> searchWinesByName(String keyword) {
        String lower = keyword.toLowerCase().trim();
        return wines.stream()
                .filter(w -> w.getName().toLowerCase().contains(lower)
                        || w.getCategoryName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        if (pricingStrategy == null) {
            throw new IllegalArgumentException("A díjszabási stratégia nem lehet null!");
        }
        this.pricingStrategy = pricingStrategy;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public TastingSession registerTastingSession(String guestName, int participantCount, List<String> wineIds)
            throws WineryException {
        if (wineIds == null || wineIds.isEmpty()) {
            throw new WineryException("Legalább 1 bort ki kell választani a kóstolóhoz!");
        }

        List<Wine> selectedWines = new ArrayList<>();
        for (String id : wineIds) {
            Wine wine = findWineById(id)
                    .orElseThrow(() -> new WineryException("Nem található bor a következő azonosítóval: " + id));
            if (wine.getStockBottles() < participantCount) {
                throw new WineryException("Nincs elegendő készlet a(z) '" + wine.getName()
                        + "' borból (elérhető: " + wine.getStockBottles() + " palack, szükséges: " + participantCount + ").");
            }
            selectedWines.add(wine);
        }

        for (Wine wine : selectedWines) {
            wine.decreaseStock(participantCount);
        }

        double totalPrice = pricingStrategy.calculateTotalPrice(selectedWines, participantCount);
        List<String> wineNames = selectedWines.stream().map(Wine::getName).collect(Collectors.toList());
        String sessionId = "TS-" + (1000 + sessions.size() + 1);

        TastingSession session = new TastingSession(
                sessionId,
                guestName,
                participantCount,
                pricingStrategy.getStrategyName(),
                totalPrice,
                wineNames
        );
        sessions.add(session);
        return session;
    }

    public List<TastingSession> getAllSessions() {
        return Collections.unmodifiableList(sessions);
    }

    public double getTotalRevenue() {
        return sessions.stream().mapToDouble(TastingSession::getTotalPriceFt).sum();
    }

    public void saveAll() throws WineryException {
        storageService.saveWines(wines, winesFilePath);
        storageService.saveSessions(sessions, sessionsFilePath);
    }
}