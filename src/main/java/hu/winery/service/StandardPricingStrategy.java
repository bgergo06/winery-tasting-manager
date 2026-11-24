package hu.winery.service;

import hu.winery.domain.Wine;
import java.util.List;

public class StandardPricingStrategy implements PricingStrategy {
    @Override
    public String getStrategyName() {
        return "Normál egyéni kóstolási díjszabás";
    }

    @Override
    public double calculateTotalPrice(List<Wine> selectedWines, int participantCount) {
        double perPerson = selectedWines.stream()
                .mapToDouble(Wine::calculateEffectiveBasePrice)
                .sum();
        return Math.round(perPerson * participantCount);
    }
}