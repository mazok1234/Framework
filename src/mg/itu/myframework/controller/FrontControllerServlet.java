package mg.itu.myframework.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.itu.myframework.executor.MethodExecutor;
import mg.itu.myframework.listener.AppStartUpListener;
import mg.itu.myframework.model.ModelAndView;
import mg.itu.myframework.registry.RouteRegistry;
import mg.itu.myframework.util.UrlMethod;

public class FrontControllerServlet extends HttpServlet {
    private final MethodExecutor methodExecutor = new MethodExecutor();
    private RouteRegistry routeRegistry;

    @Override
    public void init() throws ServletException {
        Object registry = getServletContext().getAttribute(AppStartUpListener.ROUTE_REGISTRY_ATTRIBUTE);
        if (!(registry instanceof RouteRegistry)) {
            throw new ServletException("RouteRegistry introuvable. Verifie le listener AppStartUpListener.");
        }
        this.routeRegistry = (RouteRegistry) registry;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, java.io.IOException {
        dispatch(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, java.io.IOException {
        dispatch(req, res);
    }

    private void dispatch(HttpServletRequest req, HttpServletResponse res) throws ServletException, java.io.IOException {
        String path = extractPath(req);
        String httpMethod = req.getMethod().toUpperCase();

        UrlMethod route = routeRegistry.find(path, httpMethod).orElse(null);
        if (route == null) {
            if (routeRegistry.hasUrl(path)) {
                String allowed = String.join(", ", routeRegistry.allowedMethods(path));
                res.setHeader("Allow", allowed);
                res.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Method Not Allowed");
                return;
            }
            res.sendError(HttpServletResponse.SC_NOT_FOUND, "Route not found: " + path);
            return;
        }

        try {
            Object result = methodExecutor.execute(route, req, res);
            renderResult(result, req, res);
        } catch (Exception e) {
            getServletContext().log("Erreur lors du traitement de la route " + path + " [" + httpMethod + "]", e);
            if (!res.isCommitted()) {
                res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Internal server error");
            }
        }
    }

    private void renderResult(Object result, HttpServletRequest req, HttpServletResponse res) throws ServletException, java.io.IOException {
        if (result == null) {
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }

        if (result instanceof ModelAndView modelAndView) {
            if (modelAndView.getView() == null || modelAndView.getView().isBlank()) {
                throw new ServletException("ModelAndView invalide: view vide.");
            }
            for (java.util.Map.Entry<String, Object> entry : modelAndView.getData().entrySet()) {
                req.setAttribute(entry.getKey(), entry.getValue());
            }
            RequestDispatcher dispatcher = req.getRequestDispatcher(modelAndView.getView());
            dispatcher.forward(req, res);
            return;
        }

        if (result instanceof String) {
            res.setContentType("text/plain;charset=UTF-8");
            res.getWriter().write((String) result);
            return;
        }

        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write(toJson(result));
    }

    private String extractPath(HttpServletRequest req) {
        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());
        if (path == null || path.isEmpty()) {
            return "/";
        }
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    private String toJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof java.util.Map<?, ?> map) {
            StringBuilder builder = new StringBuilder("{");
            boolean first = true;
            for (java.util.Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) {
                    builder.append(',');
                }
                first = false;
                builder.append('"').append(escapeJson(String.valueOf(entry.getKey()))).append('"').append(':');
                builder.append(toJson(entry.getValue()));
            }
            builder.append('}');
            return builder.toString();
        }
        if (value instanceof Iterable<?> iterable) {
            StringBuilder builder = new StringBuilder("[");
            boolean first = true;
            for (Object item : iterable) {
                if (!first) {
                    builder.append(',');
                }
                first = false;
                builder.append(toJson(item));
            }
            builder.append(']');
            return builder.toString();
        }
        if (value.getClass().isArray()) {
            StringBuilder builder = new StringBuilder("[");
            int length = java.lang.reflect.Array.getLength(value);
            for (int i = 0; i < length; i++) {
                if (i > 0) {
                    builder.append(',');
                }
                builder.append(toJson(java.lang.reflect.Array.get(value, i)));
            }
            builder.append(']');
            return builder.toString();
        }
        return '"' + escapeJson(String.valueOf(value)) + '"';
    }

    private String escapeJson(String input) {
        return input
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}