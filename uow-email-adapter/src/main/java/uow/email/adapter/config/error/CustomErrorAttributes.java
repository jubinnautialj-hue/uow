package uow.email.adapter.config.error;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.Map;

@Component
public class CustomErrorAttributes extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest webRequest, ErrorAttributeOptions options) {
        Map<String, Object> map = super.getErrorAttributes(webRequest, options);

        Map<String, Object> errorMap = new HashMap<>();
        errorMap.put("code", map.get("status"));
        errorMap.put("message", map.get("error"));

        Map<String, Object> newMap = new HashMap<>();
        newMap.put("error", errorMap);

        return newMap;
    }
}
