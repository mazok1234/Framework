package mg.itu.myframework.util;

import java.lang.reflect.Method;
import java.util.Objects;

public class UrlMethod {
    private final String url;
    private final String httpMethod;
    private final Class<?> controllerClass;
    private final Method targetMethod;

    public UrlMethod(String url, String httpMethod, Class<?> controllerClass, Method targetMethod) {
        this.url = url;
        this.httpMethod = httpMethod;
        this.controllerClass = controllerClass;
        this.targetMethod = targetMethod;
    }

    public String getUrl() {
        return url;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public Class<?> getControllerClass() {
        return controllerClass;
    }

    public Method getTargetMethod() {
        return targetMethod;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        UrlMethod that = (UrlMethod) obj;
        return Objects.equals(url, that.url) && Objects.equals(httpMethod, that.httpMethod);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url, httpMethod);
    }
}
