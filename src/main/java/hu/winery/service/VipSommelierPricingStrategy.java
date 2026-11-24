package hu.winery.service;

import hu.winery.domain.Wine;
import java.util.List;

public class VipSommelierPricingStrategy implements PricingStrategy {
    @Override
    public String getStrategyName() {
        return "VIP Sommelier borkóstoló csomag (+20% szakmai vezetés)";
    }

    @Override
    public double calculateTotalPrice(List<Wine> selectedWines, int participantCount) {
        double perPerson = selectedWines.stream()
                .mapToDouble(Wine::calculateEffectiveBasePrice)
                .sum();
        return Math.round(perPerson * participantCount * 1.20);
    }
}