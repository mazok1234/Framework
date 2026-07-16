package mg.itu.myframework.scanner;

import java.io.File;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class PackageScanner {

    private PackageScanner() {
    }

    public static List<Class<?>> scanPackage(String basePackage) {
        Set<Class<?>> classes = new LinkedHashSet<>();
        String packagePath = basePackage.replace('.', '/');

        try {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            Enumeration<URL> resources = classLoader.getResources(packagePath);

            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                String protocol = resource.getProtocol();

                if ("file".equals(protocol)) {
                    String decodedPath = URLDecoder.decode(resource.getPath(), StandardCharsets.UTF_8);
                    scanDirectory(classes, basePackage, new File(decodedPath), classLoader);
                } else if ("jar".equals(protocol)) {
                    scanJar(classes, resource, packagePath, classLoader);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Erreur lors du scan du package: " + basePackage, e);
        }

        return new ArrayList<>(classes);
    }

    private static void scanDirectory(Set<Class<?>> classes, String packageName, File directory, ClassLoader classLoader) {
        if (!directory.exists()) {
            return;
        }

        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(classes, packageName + "." + file.getName(), file, classLoader);
            } else if (file.getName().endsWith(".class") && !file.getName().contains("$")) {
                String className = packageName + "." + file.getName().substring(0, file.getName().length() - 6);
                loadClassSafely(classes, className, classLoader);
            }
        }
    }

    private static void scanJar(Set<Class<?>> classes, URL resource, String packagePath, ClassLoader classLoader) {
        try {
            JarURLConnection connection = (JarURLConnection) resource.openConnection();
            try (JarFile jarFile = connection.getJarFile()) {
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();
                    if (name.startsWith(packagePath) && name.endsWith(".class") && !name.contains("$")) {
                        String className = name.replace('/', '.').substring(0, name.length() - 6);
                        loadClassSafely(classes, className, classLoader);
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Erreur lors du scan du jar: " + resource, e);
        }
    }

    private static void loadClassSafely(Set<Class<?>> classes, String className, ClassLoader classLoader) {
        try {
            classes.add(Class.forName(className, false, classLoader));
        } catch (Throwable ignored) {
            // Une classe non chargeable n'empeche pas le scan global.
        }
    }
}
