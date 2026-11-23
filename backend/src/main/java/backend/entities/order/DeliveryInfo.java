package backend.entities.order;

public record DeliveryInfo(String receiverName, String phoneNumber, String email, String province,
        String shippingAddress, String note) {
}
