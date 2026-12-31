package backend.services;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Predicate;

import org.springframework.stereotype.Component;

/*
 * SOLID (Lab 12 -> Refactored for UC08):
 *   - SRP: Conforms (fixed). Extracted from PendingOrderStore so order-code formatting rules ("AIMS" +
 *     yyMMdd + 3 random characters) can evolve without modifying in-memory unpaid-order storage.
 */
/*
 * Coupling:
 *   - JDK (SecureRandom, LocalDate): Data coupling.
 * Cohesion: Functional. Single responsibility: generates unique 13-character order codes.
 */
/** Generates unique 13-character AIMS order codes ("AIMS" + yyMMdd + 3 random characters). */
@Component
public class OrderCodeGenerator {

    private static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final DateTimeFormatter DATE_PART = DateTimeFormatter.ofPattern("yyMMdd");

    private final SecureRandom random = new SecureRandom();

    public String nextUniqueCode(Predicate<String> alreadyExists) {
        String code;
        do {
            StringBuilder sb = new StringBuilder("AIMS").append(LocalDate.now().format(DATE_PART));
            for (int i = 0; i < 3; i++) {
                sb.append(LETTERS.charAt(random.nextInt(LETTERS.length())));
            }
            code = sb.toString();
        } while (alreadyExists.test(code));
        return code;
    }
}
