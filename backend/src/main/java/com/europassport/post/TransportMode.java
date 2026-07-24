package com.europassport.post;

import java.util.Arrays;
import java.util.List;

public enum TransportMode {

    TRAIN("Train", "🚆", true),
    BUS("Bus / car", "🚌", true),
    BIKE("Vélo", "🚲", true),
    WALK("À pied", "🚶", true),
    CARPOOL("Covoiturage", "🚗", true),
    FERRY("Ferry", "⛴️", false),
    CAR("Voiture (solo)", "🚙", false),
    PLANE("Avion", "✈️", false);

    private final String label;
    private final String emoji;
    private final boolean green;

    TransportMode(String label, String emoji, boolean green) {
        this.label = label;
        this.emoji = emoji;
        this.green = green;
    }

    public String getLabel() {
        return label;
    }

    public String getEmoji() {
        return emoji;
    }

    public boolean isGreen() {
        return green;
    }

    public static List<TransportMode> greenModes() {
        return Arrays.stream(values()).filter(TransportMode::isGreen).toList();
    }
}
