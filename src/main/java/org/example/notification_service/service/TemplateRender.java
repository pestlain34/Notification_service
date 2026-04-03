package org.example.notification_service.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TemplateRender {
    public String render(String template, Map<String, String> variables){
        String result = template;
        for(Map.Entry<String, String> entry: variables.entrySet()){
            String key = entry.getKey();
            String value = entry.getValue();
            result = result.replace("{{" + key + "}}", value);
        }
        return result;
    }
}
