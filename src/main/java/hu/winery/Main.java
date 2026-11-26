package hu.winery;

import hu.winery.domain.*;
import hu.winery.service.*;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {
    private static final Path WINES_PATH = Path.of("data", "wines.json");
    private static final Path SESSIONS_PATH = Path.of("data", "sessions.json");

    public static void main(String[] args) {
        WineryService service = new WineryService(WINES_PATH, SESSIONS_PATH);
        try {
            service.initializeData();
        } catch (WineryException e) {
            System.err.println("Indítási hiba az adatok betöltésekor: " + e.getMessage());
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("====================================================");
        System.out.println("   WINERY TASTING MANAGER - Pincészeti Rendszer");
        System.out.println("====================================================");

        while (running) {
            printMenu(service);
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> printWines("Összes tétel a borkínálatban:", service.getAllWines());
                    case "2" -> printWines("Borkínálat név szerint rendezve:", service.getWinesSortedByName());
                    case "3" -> printWines("Borkínálat kóstolóár szerint (növekvő):", service.getWinesSortedByPriceAsc());
                    case "4" -> printWines("Borkínálat évjárat szerint (legújabb elöl):", service.getWinesSortedByVintageDesc());
                    case "5" -> {
                        System.out.print("Keresett kulcsszó (név, típus vagy pincészet): ");
                        String kw = scanner.nextLine();
                        printWines("Keresési találatok:", service.searchWinesByName(kw));
                    }
                    case "6" -> handleAddWine(scanner, service);
                    case "7" -> handleRestock(scanner, service);
                    case "8" -> handleSwitchStrategy(scanner, service);
                    case "9" -> handleRegisterSession(scanner, service);
                    case "10" -> printSessions(service);
                    case "0" -> {
                        service.saveAll();
                        System.out.println("Adatok elmentve a data/ mappába. Viszontlátásra!");
                        running = false;
                    }
                    default -> System.out.println("Ismeretlen menüpont, válassz 0 és 10 között!");
                }
            } catch (WineryException | IllegalArgumentException e) {
                System.out.println("[HIBA] " + e.getMessage());
            }
        }
    }

    private static void printMenu(WineryService service) {
        System.out.println("\nAktív díjszabás: " + service.getPricingStrategy().getStrategyName());
        System.out.println("1. Borkínálat listázása");
        System.out.println("2. Borkínálat rendezése (Név szerint A-Z)");
        System.out.println("3. Borkínálat rendezése (Kóstolóár szerint növekvő)");
        System.out.println("4. Borkínálat rendezése (Évjárat szerint csökkenő)");
        System.out.println("5. Keresés a borok között");
        System.out.println("6. Új bor felvétele a kínálatba");
        System.out.println("7. Készlet feltöltése (palack hozzáadása)");
        System.out.println("8. Díjszabási stratégia váltása (Strategy Pattern)");
        System.out.println("9. Új borkóstoló esemény rögzítése");
        System.out.println("10. Rögzített borkóstolók és bevétel megtekintése");
        System.out.println("0. Mentés és kilépés");
        System.out.print("Választás: ");
    }

    private static void printWines(String title, List<Wine> wines) {
        System.out.println("\n--- " + title + " ---");
        if (wines.isEmpty()) {
            System.out.println("Nincs megjeleníthető tétel.");
            return;
        }
        for (Wine w : wines) {
            System.out.println("  " + w.getId() + " -> " + w);
        }
    }

    private static void handleAddWine(Scanner scanner, WineryService service) throws WineryException {
        System.out.print("Típus (1 = Vörösbor, 2 = Fehérbor, 3 = Pezsgő/Habzóbor): ");
        String type = scanner.nextLine().trim();

        System.out.print("Azonosító (pl. W-105): ");
        String id = scanner.nextLine();
        System.out.print("Bor neve: ");
        String name = scanner.nextLine();
        System.out.print("Pincészet neve: ");
        String winery = scanner.nextLine();
        System.out.print("Évjárat: ");
        int vintage = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Alap kóstolóár (Ft/dl): ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Kezdő készlet (palack): ");
        int stock = Integer.parseInt(scanner.nextLine().trim());

        Wine wine = switch (type) {
            case "1" -> {
                System.out.print("Hordós érlelés (hónap): ");
                int months = Integer.parseInt(scanner.nextLine().trim());
                yield new RedWine(id, name, winery, vintage, price, stock, months);
            }
            case "2" -> {
                System.out.print("Édességi fokozat (Száraz / Félszáraz / Édes): ");
                String sweetness = scanner.nextLine();
                yield new WhiteWine(id, name, winery, vintage, price, stock, sweetness);
            }
            case "3" -> {
                System.out.print("Tradicionális palackos erjesztés? (igen/nem): ");
                boolean trad = scanner.nextLine().trim().equalsIgnoreCase("igen");
                yield new SparklingWine(id, name, winery, vintage, price, stock, trad);
            }
            default -> throw new IllegalArgumentException("Érvénytelen bortípus választás!");
        };

        service.addWine(wine);
        service.saveAll();
        System.out.println("Sikeresen hozzáadva: " + wine);
    }

    private static void handleRestock(Scanner scanner, WineryService service) throws WineryException {
        System.out.print("Bor azonosítója: ");
        String id = scanner.nextLine();
        System.out.print("Hozzáadandó palackszám: ");
        int amount = Integer.parseInt(scanner.nextLine().trim());
        service.restockWine(id, amount);
        service.saveAll();
        System.out.println("Készlet frissítve.");
    }

    private static void handleSwitchStrategy(Scanner scanner, WineryService service) {
        System.out.println("Válassz díjszabási stratégiát:");
        System.out.println("  1. Normál egyéni díjszabás");
        System.out.println("  2. Csoportos kedvezmény");
        System.out.println("  3. VIP Sommelier borkóstoló csomag (+20%)");
        System.out.print("Választás: ");
        String choice = scanner.nextLine().trim();

        PricingStrategy strategy = switch (choice) {
            case "1" -> new StandardPricingStrategy();
            case "2" -> new GroupDiscountPricingStrategy();
            case "3" -> new VipSommelierPricingStrategy();
            default -> throw new IllegalArgumentException("Érvénytelen stratégia választás!");
        };
        service.setPricingStrategy(strategy);
        System.out.println("Új aktív stratégia: " + strategy.getStrategyName());
    }

    private static void handleRegisterSession(Scanner scanner, WineryService service) throws WineryException {
        System.out.print("Vendég / csoport neve: ");
        String guest = scanner.nextLine();
        System.out.print("Résztvevők száma (fő): ");
        int count = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Kóstolt borok azonosítói vesszővel elválasztva (pl. W-101, W-201): ");
        String rawIds = scanner.nextLine();

        List<String> ids = Arrays.stream(rawIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        TastingSession session = service.registerTastingSession(guest, count, ids);
        service.saveAll();
        System.out.println("Kóstoló sikeresen rögzítve!");
        System.out.println("  -> " + session);
    }

    private static void printSessions(WineryService service) {
        System.out.println("\n--- Rögzített borkóstoló események ---");
        List<TastingSession> sessions = service.getAllSessions();
        if (sessions.isEmpty()) {
            System.out.println("Még nem történt kóstoló rögzítése.");
            return;
        }
        for (TastingSession s : sessions) {
            System.out.println("  " + s.getSessionId() + " -> " + s);
        }
        System.out.printf("Összesített árbevétel: %.0f Ft%n", service.getTotalRevenue());
    }
}