package backend.services.productform;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import backend.exceptions.InvalidProductDataException;

/*
 * Design Decision (Stateless validation utility, no GoF pattern):
 *   - Rationale: Primitive field checks (required text, positive numbers, ISO dates, enum parsing)
 *     are shared identically across ProductFormMapper and all four strategies. Keeping them as pure
 *     static helpers avoids duplicating boilerplate without adding a chain of validator objects.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Only parses and validates primitive form field values.
 */
/*
 * Coupling:
 *   - InvalidProductDataException: Data coupling. Only a validation error message is passed.
 * Cohesion: Functional. Cohesive set of form-field parsing and validation helpers.
 */
/** Shared field parsing and validation helpers for {@link ProductFormMapper} and its strategies. */
public final class ProductFormFieldValidator {

    private ProductFormFieldValidator() {
    }

    public static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidProductDataException(field + " is required.");
        }
        return value.trim();
    }

    /** Checks the length of a text that is already known to be present. */
    public static String atMost(String value, int maxLength, String field) {
        if (value.length() > maxLength) {
            throw new InvalidProductDataException(field + " must be at most " + maxLength + " characters.");
        }
        return value;
    }

    public static String digitsOnly(String value, String field) {
        if (!value.matches("[0-9]+")) {
            throw new InvalidProductDataException(field + " must contain digits only.");
        }
        return value;
    }

    public static double positive(Double value, String field) {
        if (value == null || value <= 0) {
            throw new InvalidProductDataException(field + " must be greater than 0.");
        }
        return value;
    }

    public static Integer optionalPositive(Integer value, String field) {
        if (value != null && value <= 0) {
            throw new InvalidProductDataException(field + " must be greater than 0.");
        }
        return value;
    }

    public static LocalDate requiredDate(String value, String field) {
        return optionalDate(required(value, field), field);
    }

    public static LocalDate optionalDate(String value, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidProductDataException(field + " must be a valid date (yyyy-MM-dd).");
        }
    }

    public static <E extends Enum<E>> E parseEnum(Class<E> type, String value, String field) {
        try {
            return Enum.valueOf(type, required(value, field).toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidProductDataException(field + " is not valid.");
        }
    }

    public static List<String> splitList(String value, String separator) {
        if (value == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.stream(value.split(separator))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList());
    }

    public static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public static String formatDate(LocalDate date) {
        return date == null ? null : date.toString();
    }
}
