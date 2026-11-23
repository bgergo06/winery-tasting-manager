package hu.winery.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TastingSession {
    private final String sessionId;
    private final String guestName;
    private final int participantCount;
    private final String pricingStrategyName;
    private final double totalPriceFt;
    private final String timestamp;
    private final List<String> tastedWineNames;

    public TastingSession(String sessionId, String guestName, int participantCount,
                          String pricingStrategyName, double totalPriceFt, List<String> tastedWineNames) {
        if (guestName == null || guestName.isBlank()) {
            throw new IllegalArgumentException("A vendég vagy csoport neve nem lehet üres.");
        }
        if (participantCount <= 0) {
            throw new IllegalArgumentException("A résztvevők száma legalább 1 kell legyen.");
        }
        this.sessionId = sessionId;
        this.guestName = guestName.trim();
        this.participantCount = participantCount;
        this.pricingStrategyName = pricingStrategyName;
        this.totalPriceFt = totalPriceFt;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        this.tastedWineNames = new ArrayList<>(tastedWineNames);
    }

    public String getSessionId() { return sessionId; }
    public String getGuestName() { return guestName; }
    public int getParticipantCount() { return participantCount; }
    public String getPricingStrategyName() { return pricingStrategyName; }
    public double getTotalPriceFt() { return totalPriceFt; }
    public String getTimestamp() { return timestamp; }
    public List<String> getTastedWineNames() { return Collections.unmodifiableList(tastedWineNames); }

    @Override
    public String toString() {
        return String.format("[%s] %s (%d fő) | Díjszabás: %s | Végösszeg: %.0f Ft | Tételek: %s",
                timestamp, guestName, participantCount, pricingStrategyName, totalPriceFt, String.join(", ", tastedWineNames));
    }
}