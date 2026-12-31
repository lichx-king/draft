/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only checks the card fields.
 */
/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 *   - CreditCardPaymentScreen (caller): Data coupling. validate() takes the four card fields and the
 *     date, and returns a map of messages; every field is used.
 * Cohesion: Functional. Every check serves one task, validating one card; luhn() is the checksum
 *   used by the card number check.
 */
/** Checks the card form before paying (UI-03f). Card data stays in the browser. */
export class CardValidator {
  /** Field name to message; empty when the card is valid. */
  static validate(card: { holder: string; number: string; expiry: string; cvv: string }, today = new Date()): Record<string, string> {
    const errors: Record<string, string> = {};
    if (!card.holder.trim()) errors['holder'] = 'Enter the cardholder name.';
    const digits = card.number.replace(/\s+/g, '');
    if (!/^\d{13,19}$/.test(digits) || !CardValidator.luhn(digits)) errors['number'] = 'Enter a valid card number.';
    const match = /^(\d{2})\/(\d{2})$/.exec(card.expiry.trim());
    const month = match ? Number(match[1]) : 0;
    if (!match || month < 1 || month > 12) {
      errors['expiry'] = 'Use the format MM/YY.';
    } else if (new Date(2000 + Number(match[2]), month, 1) <= today) {
      errors['expiry'] = 'The card has expired.';
    }
    if (!/^\d{3,4}$/.test(card.cvv)) errors['cvv'] = 'Enter the 3 or 4 digit security code.';
    return errors;
  }

  private static luhn(digits: string): boolean {
    let sum = 0;
    for (let i = 0; i < digits.length; i++) {
      let d = Number(digits[digits.length - 1 - i]);
      if (i % 2 === 1) {
        d *= 2;
        if (d > 9) d -= 9;
      }
      sum += d;
    }
    return sum % 10 === 0;
  }
}
