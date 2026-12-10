package relieflink.model;

import java.util.Arrays;
import java.util.List;

/** Configurable identity and distribution settings for the active barangay. */
public record BarangayConfig(
        String barangayName,
        String cityName,
        String distributionVenue,
        String hotline,
        String defaultPurok,
        List<String> puroks
) {
    private static final List<String> DEFAULT_PUROKS = List.of(
            "Sunflower", "Riverside", "Kasilingan", "Pag-asa", "Greenhills", "Carmen", "Cabug",
            "Hermelinda", "Santol", "Rosas", "Sampaguita", "Bangkal", "Mahogany", "Sto. Niño",
            "Orchids", "Bougainvillea", "Ilang-Ilang", "San Jose", "Masagana", "Camia"
    );

    public BarangayConfig {
        barangayName = nonBlank(barangayName, "Mansilingan");
        cityName = nonBlank(cityName, "Bacolod City");
        distributionVenue = nonBlank(distributionVenue, barangayName + " Barangay Hall");
        hotline = nonBlank(hotline, "(034) 434-2100");
        defaultPurok = nonBlank(defaultPurok, DEFAULT_PUROKS.get(0));
        puroks = puroks == null || puroks.isEmpty() ? DEFAULT_PUROKS : List.copyOf(puroks);
    }

    public static BarangayConfig fromSystemProperties() {
        String barangay = System.getProperty("relieflink.barangay.name", "Mansilingan");
        String[] configuredPuroks = System.getProperty("relieflink.barangay.puroks", "")
                .split(",");
        List<String> puroks = Arrays.stream(configuredPuroks)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
        return new BarangayConfig(
                barangay,
                System.getProperty("relieflink.city.name", "Bacolod City"),
                System.getProperty("relieflink.distribution.venue", barangay + " Agro-Industrial Gymnasium"),
                System.getProperty("relieflink.barangay.hotline", "(034) 434-2100"),
                System.getProperty("relieflink.barangay.defaultPurok", puroks.isEmpty() ? "Sunflower" : puroks.get(0)),
                puroks
        );
    }

    public String fullName() {
        return "Barangay " + barangayName + ", " + cityName;
    }

    public String locationFor(String purok) {
        return fullName() + " (" + nonBlank(purok, "Purok " + defaultPurok) + ")";
    }

    private static String nonBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
