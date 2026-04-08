package org.example.notification_service.service;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class TemplateRenderTest {
    private final TemplateRender templateRender = new TemplateRender();

    @Test
    void shouldReplaceVariable(){
        String template = "Hello, {{name}}!";
        Map<String, String> vars = Map.of("name", "World");

        String result = templateRender.render(template, vars);

        assertThat(result).isEqualTo("Hello, World!");
    }

    @Test
    void shouldReturnTemplateUnchangedWhenNoVariables(){
        String template =  "Hello!";

        Map<String, String> vars = new HashMap<>();
        String result = templateRender.render(template, vars);
        assertThat(result).isEqualTo("Hello!");
    }

    @Test
    void shouldReplaceMultipleVariables (){
        String template = "{{greeting}}, {{name}}!";

        Map<String, String> vars = Map.of("greeting", "Hi", "name", "Bob");
        String result = templateRender.render(template, vars);
        assertThat(result).isEqualTo("Hi, Bob!");
    }


    @Test
    void  shouldHandleEmptyVariablesMap(){
        String template = "{{name}}";

        Map<String, String> vars = new HashMap<>();
        String result = templateRender.render(template, vars);
        assertThat(result).isEqualTo( "{{name}}");
    }
}
