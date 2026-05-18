package com.trendpilot.app.util;

import com.trendpilot.app.model.Trend;

public final class TrendFormatter {
    private TrendFormatter() {
    }

    public static String momentumLabel(Trend trend) {
        int value = trend.getMomentum();
        if (value >= 90) {
            return "Breakout";
        }
        if (value >= 80) {
            return "Fast rising";
        }
        if (value >= 70) {
            return "Growing";
        }
        return "Emerging";
    }
}
