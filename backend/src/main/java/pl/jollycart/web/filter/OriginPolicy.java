package pl.jollycart.web.filter;

import java.net.URI;
import java.util.Collection;
import java.util.Locale;
import java.util.Set;

/**
 * Reguly ochrony przed CSRF oparte na naglowku Origin (z awaryjnym Referer).
 * Port klasy OriginPolicy z wersji Spring Boot.
 *
 * Przegladarka zawsze dolacza Origin do zadan POST/PUT/PATCH/DELETE, a strona
 * trzecia nie moze go podrobic. Jesli zadanie ma ciasteczko sesji uzytkownika,
 * ale pochodzi z obcego adresu, to jest to klasyczny atak CSRF - odrzucamy je.
 *
 * Klasa nie zalezy od Servlet API, zeby dalo sie ja testowac samodzielnie.
 */
final class OriginPolicy {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    // Webhook Stripe wola serwery Stripe (bez Origin), a autoryzuje go podpis.
    private static final String WEBHOOK_PATH = "/api/payments/webhook";

    private OriginPolicy() {
    }

    /** Czy to zadanie podlega sprawdzaniu: zmienia dane i dotyczy API. */
    static boolean isChecked(String method, String path) {
        return !SAFE_METHODS.contains(method.toUpperCase(Locale.ROOT))
                && path.startsWith("/api/")
                && !WEBHOOK_PATH.equals(path);
    }

    /**
     * @param origin         naglowek Origin (moze byc null)
     * @param referer        naglowek Referer (moze byc null) - uzywany tylko, gdy nie ma Origin
     * @param sameOrigin     adres, pod ktorym serwer widzi samego siebie
     * @param allowedOrigins dozwolone adresy frontendu (np. http://localhost:5501)
     */
    static boolean isAllowed(
            String origin,
            String referer,
            String sameOrigin,
            Collection<String> allowedOrigins
    ) {
        String source;

        if (origin != null && !origin.isBlank()) {
            source = origin;
        } else if (referer != null && !referer.isBlank()) {
            source = referer;
        } else {
            // Klient bez przegladarki (curl, k6, testy): nie niesie ciasteczka ofiary,
            // wiec nie jest wektorem CSRF.
            return true;
        }

        String normalized = normalize(source);

        // "null" (np. ramka sandbox) i adresy, ktorych nie da sie odczytac - odrzucamy
        if (normalized == null) {
            return false;
        }

        if (normalized.equals(normalize(sameOrigin))) {
            return true;
        }

        for (String allowed : allowedOrigins) {
            if (normalized.equals(normalize(allowed))) {
                return true;
            }
        }

        return false;
    }

    /** Sprowadza adres do postaci schemat://host[:port] (male litery, bez domyslnego portu). */
    static String normalize(String value) {
        if (value == null) {
            return null;
        }

        try {
            URI uri = URI.create(value.trim());

            String scheme = uri.getScheme();
            String host = uri.getHost();

            if (scheme == null || host == null) {
                return null;
            }

            scheme = scheme.toLowerCase(Locale.ROOT);
            host = host.toLowerCase(Locale.ROOT);

            int port = uri.getPort();

            boolean defaultPort = port == -1
                    || ("http".equals(scheme) && port == 80)
                    || ("https".equals(scheme) && port == 443);

            return scheme + "://" + host + (defaultPort ? "" : ":" + port);

        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
