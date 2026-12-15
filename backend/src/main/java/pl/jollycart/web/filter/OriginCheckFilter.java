package pl.jollycart.web.filter;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import pl.jollycart.web.Json;

/**
 * Ochrona przed CSRF (Cross-Site Request Forgery): odrzuca zadania zmieniajace dane
 * (POST, PUT, PATCH, DELETE na /api/**), ktore pochodza z obcego adresu.
 * Odpowiednik OriginCheckFilter z wersji Spring Boot. Szczegoly decyzji: zob. OriginPolicy.
 */
public final class OriginCheckFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(OriginCheckFilter.class);

    private final List<String> allowedOrigins;

    public OriginCheckFilter(Collection<String> allowedOrigins) {
        this.allowedOrigins = List.copyOf(allowedOrigins);
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        if (!OriginPolicy.isChecked(request.getMethod(), request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }

        String origin = request.getHeader("Origin");
        String referer = request.getHeader("Referer");

        if (OriginPolicy.isAllowed(origin, referer, sameOrigin(request), allowedOrigins)) {
            chain.doFilter(request, response);
            return;
        }

        log.warn("Zablokowano {} {} - żądanie z niedozwolonego źródła (Origin={})",
                request.getMethod(), request.getRequestURI(), abbreviate(origin != null ? origin : referer));

        Json.write(response, HttpServletResponse.SC_FORBIDDEN,
                Map.of("message", "Żądanie z niedozwolonego źródła"));
    }

    // Adres, pod ktorym serwer widzi samego siebie.
    private static String sameOrigin(HttpServletRequest request) {
        String scheme = request.getScheme();
        int port = request.getServerPort();

        boolean defaultPort = ("http".equals(scheme) && port == 80)
                || ("https".equals(scheme) && port == 443);

        return scheme + "://" + request.getServerName() + (defaultPort ? "" : ":" + port);
    }

    private static String abbreviate(String value) {
        if (value == null) {
            return "brak";
        }

        String clean = value.replaceAll("[\\p{Cntrl}]", " ");

        return clean.length() > 120 ? clean.substring(0, 120) + "..." : clean;
    }
}
