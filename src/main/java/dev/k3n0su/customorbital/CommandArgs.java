package dev.k3n0su.customorbital;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CommandArgs {

    public static final double WORLD_LIMIT = 29_999_984;
    public static final double HEIGHT_LIMIT = 4096;

    private CommandArgs() {
    }

    public static List<String> prefixed(Iterable<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                matches.add(option);
            }
        }
        return matches;
    }

    public static double[] parseCoordinates(String x, String y, String z) {
        try {
            double px = Double.parseDouble(x);
            double py = Double.parseDouble(y);
            double pz = Double.parseDouble(z);
            if (!Double.isFinite(px) || !Double.isFinite(py) || !Double.isFinite(pz)) {
                return null;
            }
            if (Math.abs(px) > WORLD_LIMIT || Math.abs(pz) > WORLD_LIMIT || Math.abs(py) > HEIGHT_LIMIT) {
                return null;
            }
            return new double[]{px, py, pz};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
