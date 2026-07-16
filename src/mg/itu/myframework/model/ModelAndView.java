package mg.itu.myframework.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModelAndView {
    private String view;
    private final Map<String, Object> data = new LinkedHashMap<>();

    public ModelAndView() {
    }

    public ModelAndView(String view) {
        this.view = view;
    }

    public String getView() {
        return view;
    }

    public void setView(String view) {
        this.view = view;
    }

    public Map<String, Object> getData() {
        return Collections.unmodifiableMap(data);
    }

    public ModelAndView addAttribute(String key, Object value) {
        data.put(key, value);
        return this;
    }
}
