package backend.subsystems;

import java.time.LocalDateTime;

/** qrData is the text encoded in the QR image; qrLink, when not null, is a ready-made image of it. */
public record QRCode(String orderCode, int amount, String content, String qrData, String qrLink, String transactionId,
        LocalDateTime expiresAt) {
}
