package hu.winery.service;

import hu.winery.domain.Wine;
import java.util.List;

public interface PricingStrategy {
    String getStrategyName();
    double calculateTotalPrice(List<Wine> selectedWines, int participantCount);
}