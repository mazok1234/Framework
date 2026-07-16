package mg.itu.myframework.scanner;

import mg.itu.myframework.annotation.Controller;
import mg.itu.myframework.annotation.GetMapping;
import mg.itu.myframework.annotation.PostMapping;
import mg.itu.myframework.annotation.UrlMapping;
import mg.itu.myframework.registry.RouteRegistry;
import mg.itu.myframework.util.UrlMethod;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class FinderAnnotation {

    private FinderAnnotation() {
    }

    public static RouteRegistry buildRegistry(List<String> basePackages) {
        RouteRegistry registry = new RouteRegistry();
        for (String basePackage : basePackages) {
            if (basePackage == null || basePackage.trim().isEmpty()) {
                continue;
            }
            RouteRegistry partial = buildRegistry(basePackage.trim());
            registry.merge(partial);
        }
        return registry;
    }

    public static RouteRegistry buildRegistry(String basePackage) {
        RouteRegistry registry = new RouteRegistry();
        List<Class<?>> controllers = findControllers(basePackage);

        for (Class<?> controller : controllers) {
            for (Method method : controller.getDeclaredMethods()) {
                UrlMethod route = toRoute(controller, method);
                if (route != null) {
                    registry.register(route);
                }
            }
        }
        return registry;
    }

    public static List<Class<?>> findControllers(String basePackage) {
        List<Class<?>> allClasses = PackageScanner.scanPackage(basePackage);
        List<Class<?>> controllers = new ArrayList<>();
        for (Class<?> clazz : allClasses) {
            if (clazz.isAnnotationPresent(Controller.class)) {
                controllers.add(clazz);
            }
        }
        return controllers;
    }

    private static UrlMethod toRoute(Class<?> controller, Method method) {
        if (method.isAnnotationPresent(GetMapping.class)) {
            String url = normalizeUrl(method.getAnnotation(GetMapping.class).value());
            return new UrlMethod(url, "GET", controller, method);
        }

        if (method.isAnnotationPresent(PostMapping.class)) {
            String url = normalizeUrl(method.getAnnotation(PostMapping.class).value());
            return new UrlMethod(url, "POST", controller, method);
        }

        if (method.isAnnotationPresent(UrlMapping.class)) {
            UrlMapping mapping = method.getAnnotation(UrlMapping.class);
            String url = normalizeUrl(mapping.value());
            String httpMethod = normalizeMethod(mapping.method());
            return new UrlMethod(url, httpMethod, controller, method);
        }

        return null;
    }

    private static String normalizeMethod(String method) {
        if (method == null || method.isBlank()) {
            return "GET";
        }
        return method.trim().toUpperCase(Locale.ROOT);
    }

    private static String normalizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IllegalStateException("Une route ne peut pas avoir une URL vide.");
        }
        String url = rawUrl.trim();
        if (!url.startsWith("/")) {
            url = "/" + url;
        }
        if (url.length() > 1 && url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }
}
