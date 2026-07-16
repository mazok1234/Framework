package mg.itu.myframework.registry;

import mg.itu.myframework.util.UrlMethod;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class RouteRegistry {
    private final Map<String, UrlMethod> routes = new LinkedHashMap<>();
    private final Map<String, Set<String>> methodsByUrl = new LinkedHashMap<>();

    public void register(UrlMethod route) {
        String key = key(route.getUrl(), route.getHttpMethod());
        if (routes.containsKey(key)) {
            throw new IllegalStateException("Route dupliquee detectee: " + route.getUrl() + " [" + route.getHttpMethod() + "]");
        }
        routes.put(key, route);
        methodsByUrl.computeIfAbsent(route.getUrl(), ignored -> new LinkedHashSet<>())
                .add(route.getHttpMethod());
    }

    public Optional<UrlMethod> find(String url, String httpMethod) {
        return Optional.ofNullable(routes.get(key(url, httpMethod)));
    }

    public boolean hasUrl(String url) {
        return methodsByUrl.containsKey(url);
    }

    public Set<String> allowedMethods(String url) {
        Set<String> methods = methodsByUrl.get(url);
        return methods == null ? Collections.emptySet() : Collections.unmodifiableSet(methods);
    }

    public int size() {
        return routes.size();
    }

    public Collection<UrlMethod> getAllRoutes() {
        return Collections.unmodifiableCollection(routes.values());
    }

    public void merge(RouteRegistry other) {
        for (UrlMethod route : other.getAllRoutes()) {
            register(route);
        }
    }

    private String key(String url, String method) {
        return normalizeUrl(url) + "#" + normalizeHttpMethod(method);
    }

    private String normalizeUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return "/";
        }
        String normalized = url.trim();
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String normalizeHttpMethod(String method) {
        if (method == null) {
            return "GET";
        }
        return method.trim().toUpperCase(Locale.ROOT);
    }
}
