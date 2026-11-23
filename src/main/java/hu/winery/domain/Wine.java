package hu.winery.domain;

import java.util.Objects;

public abstract class Wine implements Comparable<Wine> {
    private final String id;
    private String name;
    private String wineryName;
    private int vintage;
    private double baseTastingPriceFt;
    private int stockBottles;

    protected Wine(String id, String name, String wineryName, int vintage, double baseTastingPriceFt, int stockBottles) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("A bor azonosítója nem lehet üres.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A bor neve nem lehet üres.");
        }
        if (vintage < 1900 || vintage > 2026) {
            throw new IllegalArgumentException("Érvénytelen évjárat: " + vintage);
        }
        if (baseTastingPriceFt < 0) {
            throw new IllegalArgumentException("A kóstolási alapár nem lehet negatív.");
        }
        if (stockBottles < 0) {
            throw new IllegalArgumentException("A készlet nem lehet negatív.");
        }

        this.id = id.trim();
        this.name = name.trim();
        this.wineryName = (wineryName == null || wineryName.isBlank()) ? "Ismeretlen pincészet" : wineryName.trim();
        this.vintage = vintage;
        this.baseTastingPriceFt = baseTastingPriceFt;
        this.stockBottles = stockBottles;
    }

    public abstract String getWineType();
    public abstract String getServingRecommendation();
    public abstract double getTastingPriceMultiplier();

    public double calculateEffectiveBasePrice() {
        return Math.round(baseTastingPriceFt * getTastingPriceMultiplier());
    }

    public void consumeBottle() {
        if (stockBottles <= 0) {
            throw new IllegalStateException("Elfogyott a készlet ebből a tételből: " + name);
        }
        stockBottles--;
    }

    public void restock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("A feltöltött mennyiségnek pozitívnak kell lennie.");
        }
        stockBottles += amount;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getWineryName() { return wineryName; }
    public int getVintage() { return vintage; }
    public double getBaseTastingPriceFt() { return baseTastingPriceFt; }
    public int getStockBottles() { return stockBottles; }

    public void setBaseTastingPriceFt(double baseTastingPriceFt) {
        if (baseTastingPriceFt < 0) {
            throw new IllegalArgumentException("Az ár nem lehet negatív.");
        }
        this.baseTastingPriceFt = baseTastingPriceFt;
    }

    @Override
    public int compareTo(Wine other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%d) - %s | Alapár: %.0f Ft/dl | Készlet: %d palack | %s",
                getWineType(), name, vintage, wineryName, calculateEffectiveBasePrice(), stockBottles, getServingRecommendation());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Wine wine)) return false;
        return Objects.equals(id, wine.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}