package hu.winery.service;

import hu.winery.domain.Wine;
import java.util.List;

public class GroupDiscountPricingStrategy implements PricingStrategy {
    @Override
    public String getStrategyName() {
        return "Csoportos kedvezmény (5+ fő esetén -15%)";
    }

    @Override
    public double calculateTotalPrice(List<Wine> selectedWines, int participantCount) {
        double perPerson = selectedWines.stream()
                .mapToDouble(Wine::calculateEffectiveBasePrice)
                .sum();
        double rawTotal = perPerson * participantCount;
        return participantCount >= 5 ? Math.round(rawTotal * 0.85) : Math.round(rawTotal);
    }
}