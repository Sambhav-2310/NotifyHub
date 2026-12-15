package NotifyHub.util;

import NotifyHub.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TemplateEngineTest {

    private final TemplateEngine engine =
            new TemplateEngine();

    @Test
    void testPlaceholderReplacement() {

        String result = engine.render(
                "Hello {{username}}, welcome to {{appName}}!",
                Map.of(
                        "username", "Rahul",
                        "appName", "FinTrack"
                )
        );

        assertEquals(
                "Hello Rahul, welcome to FinTrack!",
                result);
    }

    @Test
    void testMissingVariable() {

        assertThrows(BadRequestException.class, () ->
                engine.render(
                        "Hello {{username}}",
                        Map.of()));
    }

    @Test
    void testSpecialCharacters() {

        String result = engine.render(
                "Total amount: {{amount}}",
                Map.of("amount", "$100"));

        assertEquals("Total amount: $100", result);
    }

    @Test
    void testRepeatedPlaceholder() {

        String result = engine.render(
                "Hello {{name}}, goodbye {{name}}!",
                Map.of("name", "Rahul"));

        assertEquals(
                "Hello Rahul, goodbye Rahul!",
                result);
    }
}