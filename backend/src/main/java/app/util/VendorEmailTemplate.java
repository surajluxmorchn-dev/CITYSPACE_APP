
package app.util;

import java.io.IOException;
import java.io.InputStream;

import java.nio.charset.StandardCharsets;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailPreparationException;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import app.dto.VendorEmailDto;

@Component
public class VendorEmailTemplate {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy, hh:mm a",
                    Locale.ENGLISH
            );

    private static final Pattern PLACEHOLDER =
            Pattern.compile("\\{\\{([a-zA-Z]+)\\}\\}");

    // ======================================
    // BLOCK EMAIL TEMPLATE
    // ======================================

    public String blockEmail(
            VendorEmailDto dto,
            String companyName,
            String supportEmail) {

        Map<String, String> values =
                commonValues(dto, companyName, supportEmail);

        boolean permanentBlock =
                dto.getBlockEndDate() == null;

        values.put(
                "blockReason",
                dto.getBlockReason()
        );

        values.put(
                "suspensionType",

                permanentBlock
                ? "suspended until further notice"
                : "temporarily suspended"
        );

        values.put(
                "reactivationMessage",

                permanentBlock

                ? "Your account will remain suspended "
                  + "until further administrative review."

                : "Your account is expected to be reactivated "
                  + "after the suspension period, subject to "
                  + "applicable platform policies and "
                  + "administrative review."
        );

        return loadTemplate(
                "email-templates/vendor-block.html",
                values
        );
    }

    // ======================================
    // UNBLOCK EMAIL TEMPLATE
    // ======================================

    public String unblockEmail(
            VendorEmailDto dto,
            String companyName,
            String supportEmail) {

        Map<String, String> values =
                commonValues(dto, companyName, supportEmail);

        values.put(
                "unblockedDate",
                formatDate(dto.getUnblockedDate())
        );

        return loadTemplate(
                "email-templates/vendor-unblock.html",
                values
        );
    }

    // ======================================
    // COMMON VENDOR INFORMATION
    // ======================================

    private Map<String, String> commonValues(
            VendorEmailDto dto,
            String companyName,
            String supportEmail) {

        Map<String, String> values =
                new HashMap<>();

        values.put("vendorId", dto.getVendorId());

        values.put("vendorName", dto.getVendorName());

        values.put("companyName", companyName);

        values.put("supportEmail", supportEmail);

        values.put(
                "blockStartDate",
                formatDate(dto.getBlockStartDate())
        );

        values.put(
                "blockEndDate",

                dto.getBlockEndDate() == null

                ? "Until Further Notice"

                : formatDate(dto.getBlockEndDate())
        );

        return values;
    }

    // ======================================
    // LOAD HTML TEMPLATE
    // ======================================

    private String loadTemplate(
            String filePath,
            Map<String, String> values) {

        try (InputStream inputStream =
                     new ClassPathResource(filePath)
                             .getInputStream()) {

            String template = new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );

            Matcher matcher =
                    PLACEHOLDER.matcher(template);

            return matcher.replaceAll(match -> {

                String key = match.group(1);

                if (!values.containsKey(key)) {

                    throw new MailPreparationException(
                            "Missing email placeholder: " + key
                    );
                }

                String value = values.get(key);

                String escapedValue =
                        value == null
                        ? ""
                        : HtmlUtils.htmlEscape(value);

                return Matcher.quoteReplacement(
                        escapedValue
                );
            });

        } catch (IOException e) {

            throw new MailPreparationException(
                    "Unable to load email template",
                    e
            );
        }
    }

    // ======================================
    // DATE FORMATTER
    // ======================================

    private String formatDate(LocalDateTime date) {

        return date == null

                ? "Not Available"

                : date.format(FORMATTER);
    }
}
