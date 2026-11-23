package backend.dto;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import backend.entities.order.DeliveryInfo;
import backend.exceptions.InvalidDeliveryInfoException;

/** Delivery information form (UI-03b). Field names follow the delivery screen. */
public record DeliveryInfoRequest(String customerName, String phone, String email, String address, String province) {

    private static final Pattern PHONE = Pattern.compile("^(0\\d{9}|\\+84\\d{9})$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /** Throws InvalidDeliveryInfoException with one message per wrong field. */
    public void validate() {
        Map<String, String> errors = new LinkedHashMap<>();
        if (blank(customerName)) errors.put("customerName", "Please enter the receiver's name.");
        if (blank(phone)) errors.put("phone", "Please enter a phone number.");
        else if (!PHONE.matcher(phone.trim()).matches()) errors.put("phone", "Enter 10 digits starting with 0, or +84 and 9 digits.");
        if (blank(email)) errors.put("email", "Please enter an email address.");
        else if (!EMAIL.matcher(email.trim()).matches()) errors.put("email", "The email address is not valid.");
        if (blank(address)) errors.put("address", "Please enter the shipping address.");
        if (blank(province)) errors.put("province", "Please choose a province or city.");
        if (!errors.isEmpty()) {
            throw new InvalidDeliveryInfoException(errors);
        }
    }

    public DeliveryInfo toEntity() {
        return new DeliveryInfo(customerName.trim(), phone.trim(), email.trim(), province.trim(), address.trim(), null);
    }

    public static DeliveryInfoRequest fromEntity(DeliveryInfo d) {
        return new DeliveryInfoRequest(d.receiverName(), d.phoneNumber(), d.email(), d.shippingAddress(), d.province());
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
