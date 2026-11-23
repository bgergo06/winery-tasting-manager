package hu.winery.domain;

public class WhiteWine extends Wine {
    private final String sweetnessLevel;

    public WhiteWine(String id, String name, String wineryName, int vintage, double baseTastingPriceFt, int stockBottles, String sweetnessLevel) {
        super(id, name, wineryName, vintage, baseTastingPriceFt, stockBottles);
        this.sweetnessLevel = (sweetnessLevel == null || sweetnessLevel.isBlank()) ? "Száraz" : sweetnessLevel.trim();
    }

    public String getSweetnessLevel() {
        return sweetnessLevel;
    }

    @Override
    public String getWineType() {
        return "Fehérbor (" + sweetnessLevel + ")";
    }

    @Override
    public String getServingRecommendation() {
        return sweetnessLevel.equalsIgnoreCase("Édes")
                ? "8-10 °C-ra behűtve, desszertpohárban"
                : "10-12 °C-ra behűtve felszolgálandó";
    }

    @Override
    public double getTastingPriceMultiplier() {
        return sweetnessLevel.equalsIgnoreCase("Édes") ? 1.25 : 1.00;
    }
}