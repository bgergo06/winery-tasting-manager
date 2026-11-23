package hu.winery.domain;

public class RedWine extends Wine {
    private final int oakAgedMonths;

    public RedWine(String id, String name, String wineryName, int vintage, double baseTastingPriceFt, int stockBottles, int oakAgedMonths) {
        super(id, name, wineryName, vintage, baseTastingPriceFt, stockBottles);
        if (oakAgedMonths < 0) {
            throw new IllegalArgumentException("A hordós érlelés hónapjainak száma nem lehet negatív.");
        }
        this.oakAgedMonths = oakAgedMonths;
    }

    public int getOakAgedMonths() {
        return oakAgedMonths;
    }

    @Override
    public String getWineType() {
        return "Vörösbor";
    }

    @Override
    public String getServingRecommendation() {
        return oakAgedMonths >= 12
                ? "16-18 °C-on, legalább 30 perc dekantálás ajánlott (" + oakAgedMonths + " hó hordó)"
                : "15-17 °C-on felszolgálandó";
    }

    @Override
    public double getTastingPriceMultiplier() {
        return oakAgedMonths >= 12 ? 1.30 : 1.10;
    }
}