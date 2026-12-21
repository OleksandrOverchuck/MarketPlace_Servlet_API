package pl.jollycart.offer;

/** Parametry paginacji publicznej listy ogłoszeń (identyczne w obu implementacjach). */
public final class OfferPaging {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    private OfferPaging() {
    }

    /** Rozmiar mniejszy niż 1 oznacza domyślny; większy niż MAX_SIZE jest przycinany. */
    public static int size(int requested) {
        return requested < 1 ? DEFAULT_SIZE : Math.min(requested, MAX_SIZE);
    }

    /** Numeracja od 0. Górne ograniczenie chroni przed przepełnieniem offsetu. */
    public static int page(int requested, int size) {
        return Math.max(0, Math.min(requested, Integer.MAX_VALUE / size));
    }
}
