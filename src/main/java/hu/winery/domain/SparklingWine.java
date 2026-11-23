package hu.winery.domain;

public class SparklingWine extends Wine {
    private final boolean traditionalMethod;

    public SparklingWine(String id, String name, String wineryName, int vintage, double baseTastingPriceFt, int stockBottles, boolean traditionalMethod) {
        super(id, name, wineryName, vintage, baseTastingPriceFt, stockBottles);
        this.traditionalMethod = traditionalMethod;
    }

    public boolean isTraditionalMethod() {
        return traditionalMethod;
    }

    @Override
    public String getWineType() {
        return traditionalMethod ? "Tradicionális pezsgő" : "Habzóbor";
    }

    @Override
    public String getServingRecommendation() {
        return "6-8 °C-ra hűtve, tulipán alakú pezsgőspohárban";
    }

    @Override
    public double getTastingPriceMultiplier() {
        return traditionalMethod ? 1.50 : 1.15;
    }
}