package NotifyHub.util;

import NotifyHub.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class TemplateEngine {

    private static final Pattern PLACEHOLDER_PATTERN =
            Pattern.compile("\\{\\{([a-zA-Z_][a-zA-Z0-9_]*)\\}\\}");

    public String render(
            String template,
            Map<String, String> variables) {

        if (template == null) {
            throw new BadRequestException("Template cannot be null");
        }

        if (variables == null) {
            variables = Map.of();
        }

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);

        StringBuilder result = new StringBuilder();

        while (matcher.find()) {

            String key = matcher.group(1);

            String value = variables.get(key);

            if (value == null) {
                throw new BadRequestException(
                        "Missing template variable: " + key);
            }

            matcher.appendReplacement(
                    result,
                    Matcher.quoteReplacement(value));
        }

        matcher.appendTail(result);

        return result.toString();
    }

    public void validateSyntax(String template) {

        if (template == null) {
            throw new BadRequestException(
                    "Template cannot be null");
        }

        if (template.contains("{{{") ||
                template.contains("}}}")) {

            throw new BadRequestException(
                    "Invalid template placeholder syntax");
        }

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);

        int lastEnd = 0;

        while (matcher.find()) {

            validateRemainingText(
                    template.substring(lastEnd, matcher.start()));

            lastEnd = matcher.end();
        }

        validateRemainingText(template.substring(lastEnd));
    }

    private void validateRemainingText(String text) {

        if (text.contains("{{") || text.contains("}}")) {

            throw new BadRequestException(
                    "Invalid template placeholder syntax");
        }
    }
}