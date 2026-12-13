package security;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;


public final class AdminSecurity {
    private AdminSecurity() { }

    public static boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("usuarioLogado") instanceof String;
    }

    public static boolean requireAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setHeader("Cache-Control", "no-store");
        if (isAuthenticated(request)) return true;
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"message\":\"Autenticação necessária\"}");
        return false;
    }

    public static boolean requireSameOrigin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isSameOrigin(request)) return true;
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"message\":\"Origem não autorizada\"}");
        return false;
    }

    private static boolean isSameOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin == null || origin.isBlank()) {
            String referer = request.getHeader("Referer");
            if (referer == null || referer.isBlank()) return false;
            try {
                URI refererUri = new URI(referer);
                origin = refererUri.getScheme() + "://" + refererUri.getRawAuthority();
            } catch (URISyntaxException ex) {
                return false;
            }
        }

        try {
            URI source = new URI(origin);
            if (source.getScheme() == null || source.getRawAuthority() == null || source.getUserInfo() != null) return false;

            String forwardedProto = firstHeaderValue(request.getHeader("X-Forwarded-Proto"));
            String expectedScheme = forwardedProto == null ? request.getScheme() : forwardedProto;
            String forwardedHost = firstHeaderValue(request.getHeader("X-Forwarded-Host"));
            String expectedAuthority = forwardedHost == null ? request.getHeader("Host") : forwardedHost;
            if (expectedAuthority == null || expectedAuthority.isBlank()) {
                int port = request.getServerPort();
                expectedAuthority = request.getServerName();
                if (!(port == 80 && "http".equalsIgnoreCase(expectedScheme))
                        && !(port == 443 && "https".equalsIgnoreCase(expectedScheme))) {
                    expectedAuthority += ":" + port;
                }
            }
            return expectedScheme != null
                    && source.getScheme().equalsIgnoreCase(expectedScheme)
                    && source.getRawAuthority().equalsIgnoreCase(expectedAuthority);
        } catch (URISyntaxException ex) {
            return false;
        }
    }

    private static String firstHeaderValue(String value) {
        if (value == null) return null;
        String first = value.split(",", 2)[0].trim();
        return first.isEmpty() ? null : first;
    }
}
