package mg.itu.myframework.util;

import mg.itu.myframework.annotation.GetMapping;
import mg.itu.myframework.annotation.PostMapping;
import mg.itu.myframework.annotation.UrlMapping;
import mg.itu.myframework.scanner.PackageScanner;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ClassUtil {

    public static List<Class<?>> getClassesWithAnnotation(List<String> packageNames, Map<UrlMethod, MethodClassMapping> urlMappings, Class<? extends Annotation> annotation) {
        List<Class<?>> classes = new ArrayList<>();
        for (String packageName : packageNames) {
            classes.addAll(getClasses(packageName));
        }
        List<Class<?>> result = new ArrayList<>();
        for (Class<?> clazz : classes) {
            if (clazz.isAnnotationPresent(annotation)) {
                result.add(clazz);
                for (Method method : clazz.getDeclaredMethods()) {
                    UrlMethod urlMethod = null;
                    if (method.isAnnotationPresent(GetMapping.class)) {
                        String url = normalizeUrl(method.getAnnotation(GetMapping.class).value());
                        urlMethod = new UrlMethod(url, "GET", clazz, method);
                    } else if (method.isAnnotationPresent(PostMapping.class)) {
                        String url = normalizeUrl(method.getAnnotation(PostMapping.class).value());
                        urlMethod = new UrlMethod(url, "POST", clazz, method);
                    } else if (method.isAnnotationPresent(UrlMapping.class)) {
                        UrlMapping urlMapping = method.getAnnotation(UrlMapping.class);
                        String url = normalizeUrl(urlMapping.value());
                        String httpMethod = urlMapping.method().toUpperCase();
                        urlMethod = new UrlMethod(url, httpMethod, clazz, method);
                    }

                    if (urlMethod != null) {
                        MethodClassMapping mapping = new MethodClassMapping(clazz, method);
                        if (urlMappings.containsKey(urlMethod)) {
                            throw new IllegalStateException("Route dupliquee detectee: " + urlMethod.getUrl() + " [" + urlMethod.getHttpMethod() + "]");
                        }
                        urlMappings.put(urlMethod, mapping);
                    }
                }
            }
        }
        return result;
    }

    public static List<Class<?>> getClasses(String packageName) {
        return PackageScanner.scanPackage(packageName);
    }

    private static String normalizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            return "/";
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