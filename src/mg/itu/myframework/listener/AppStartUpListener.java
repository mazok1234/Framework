package mg.itu.myframework.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import mg.itu.myframework.registry.RouteRegistry;
import mg.itu.myframework.scanner.FinderAnnotation;

import java.util.ArrayList;
import java.util.List;

@WebListener
public class AppStartUpListener implements ServletContextListener {

    public static final String ROUTE_REGISTRY_ATTRIBUTE = "myframework.routeRegistry";

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        try {
            String configuredPackages = sce.getServletContext().getInitParameter("basePackage");
            if (configuredPackages == null || configuredPackages.trim().isEmpty()) {
                configuredPackages = sce.getServletContext().getInitParameter("packageNames");
            }

            if (configuredPackages == null || configuredPackages.trim().isEmpty()) {
                throw new IllegalStateException("Le context-param 'basePackage' (ou 'packageNames') est introuvable dans web.xml.");
            }

            List<String> basePackages = parsePackages(configuredPackages);
            RouteRegistry routeRegistry = FinderAnnotation.buildRegistry(basePackages);

            sce.getServletContext().setAttribute(ROUTE_REGISTRY_ATTRIBUTE, routeRegistry);
            sce.getServletContext().log("Framework initialise. Routes detectees: " + routeRegistry.size());
        } catch (Exception e) {
            sce.getServletContext().log("Erreur lors de l'initialisation du framework.", e);
            throw new RuntimeException(e);
        }
    }

    private List<String> parsePackages(String configuredPackages) {
        String[] raw = configuredPackages.split("[;,]");
        List<String> values = new ArrayList<>();
        for (String item : raw) {
            if (item != null && !item.trim().isEmpty()) {
                values.add(item.trim());
            }
        }
        return values;
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        sce.getServletContext().removeAttribute(ROUTE_REGISTRY_ATTRIBUTE);
    }
}