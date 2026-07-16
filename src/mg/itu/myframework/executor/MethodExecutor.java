package mg.itu.myframework.executor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.itu.myframework.util.UrlMethod;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

public class MethodExecutor {

    public Object execute(UrlMethod route, HttpServletRequest request, HttpServletResponse response) {
        try {
            Object controller = route.getControllerClass().getDeclaredConstructor().newInstance();
            Method targetMethod = route.getTargetMethod();
            targetMethod.setAccessible(true);
            Object[] args = buildArguments(targetMethod, request, response);
            return targetMethod.invoke(controller, args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            throw new RuntimeException("Erreur dans la methode controleur: " + route.getTargetMethod().getName(), cause);
        } catch (Exception e) {
            throw new RuntimeException("Erreur d'execution de la route " + route.getUrl() + " [" + route.getHttpMethod() + "]", e);
        }
    }

    private Object[] buildArguments(Method method, HttpServletRequest request, HttpServletResponse response) {
        Parameter[] parameters = method.getParameters();
        Object[] args = new Object[parameters.length];

        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            Class<?> type = parameter.getType();

            if (HttpServletRequest.class.isAssignableFrom(type)) {
                args[i] = request;
                continue;
            }

            if (HttpServletResponse.class.isAssignableFrom(type)) {
                args[i] = response;
                continue;
            }

            String rawValue = request.getParameter(parameter.getName());
            args[i] = convert(rawValue, type, parameter.getName());
        }

        return args;
    }

    private Object convert(String rawValue, Class<?> targetType, String parameterName) {
        if (rawValue == null) {
            if (targetType.isPrimitive()) {
                throw new IllegalArgumentException("Le parametre obligatoire '" + parameterName + "' est manquant.");
            }
            return null;
        }

        String value = rawValue.trim();

        if (targetType == String.class) {
            return value;
        }
        if (targetType == int.class || targetType == Integer.class) {
            return Integer.parseInt(value);
        }
        if (targetType == long.class || targetType == Long.class) {
            return Long.parseLong(value);
        }
        if (targetType == double.class || targetType == Double.class) {
            return Double.parseDouble(value);
        }
        if (targetType == float.class || targetType == Float.class) {
            return Float.parseFloat(value);
        }
        if (targetType == boolean.class || targetType == Boolean.class) {
            return Boolean.parseBoolean(value);
        }
        if (targetType == short.class || targetType == Short.class) {
            return Short.parseShort(value);
        }
        if (targetType == byte.class || targetType == Byte.class) {
            return Byte.parseByte(value);
        }
        if (targetType == char.class || targetType == Character.class) {
            if (value.length() != 1) {
                throw new IllegalArgumentException("Le parametre '" + parameterName + "' doit contenir un seul caractere.");
            }
            return value.charAt(0);
        }

        throw new IllegalArgumentException("Type de parametre non supporte: " + targetType.getName() + " pour '" + parameterName + "'.");
    }
}
