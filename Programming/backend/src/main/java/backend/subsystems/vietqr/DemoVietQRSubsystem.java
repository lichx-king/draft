package backend.subsystems.vietqr;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import backend.exceptions.PaymentException;
import backend.subsystems.IPaymentQRCode;
import backend.subsystems.IPaymentQRSimulator;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import backend.subsystems.QRCode;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: ConcreteStrategy for demo/development environments, instantiated by VietQRConfig rather
 *     than self-registering with @Component.
 *   - Purpose: Implements both IPaymentQRCode (payment strategy) and IPaymentQRSimulator (transfer
 *     simulation), so a live gateway can replace it in VietQRConfig without changing the consumers.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - OCP: Conforms (fixed). Removed hard-coded @Component; gateway selection is now externalized in
 *     VietQRConfig via aims.vietqr.mode without editing this class.
 *   - LSP: Conforms. Fulfils both IPaymentQRCode and IPaymentQRSimulator contracts.
 *   - ISP & DIP: Conforms. PayOrderController sees only IPaymentQRCode; VietQRDemoController sees only
 *     IPaymentQRSimulator.
 */
/*
 * Coupling:
 *   - IPaymentQRCode, IPaymentQRSimulator: Data coupling. Callers pass only orderCode, amount and content.
 *   - QRCode, PaymentStatus: Stamp coupling. Creates and returns whole records.
 *   - PaymentException: Data coupling. Only a message is passed.
 * Cohesion: Functional. generateQRCode(), checkPaymentStatus() and markPaid() operate on the issued QR store.
 */
/**
 * Demo ConcreteStrategy for VietQR, the only one until a live merchant adapter is written.
 * Encodes a standard EMVCo / NAPAS 247 VietQR payload (with CRC-16/CCITT-FALSE), renders a scannable
 * PNG data URL into {@code qrLink}, and transitions the QR to PAID when {@code markPaid()} is invoked.
 */
public class DemoVietQRSubsystem implements IPaymentQRCode, IPaymentQRSimulator {

    private static final int VALID_MINUTES = 15;
    private static final int QR_IMAGE_SIZE = 320;
    private static final String DEFAULT_BANK_BIN = "970422";
    private static final String DEFAULT_ACCOUNT_NUMBER = "0000000000";
    private static final String NAPAS_GUID = "A000000727";
    private static final String SERVICE_ACCOUNT_TRANSFER = "QRIBFTTA";

    private record Issued(QRCode qr, boolean paid, LocalDateTime paidAt) {
    }

    private final String bankBin;
    private final String accountNumber;
    private final Map<String, Issued> issued = new ConcurrentHashMap<>();

    public DemoVietQRSubsystem() {
        this(DEFAULT_BANK_BIN, DEFAULT_ACCOUNT_NUMBER);
    }

    public DemoVietQRSubsystem(String bankBin, String accountNumber) {
        this.bankBin = (bankBin == null || bankBin.isBlank()) ? DEFAULT_BANK_BIN : bankBin.trim();
        this.accountNumber = (accountNumber == null || accountNumber.isBlank())
                ? DEFAULT_ACCOUNT_NUMBER
                : accountNumber.trim();
    }

    @Override
    public QRCode generateQRCode(String orderCode, int amount, String content) {
        String transactionId = "DEMO" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        String qrData = buildVietQRPayload(amount, content);
        String qrLink = renderQrPngDataUrl(qrData);
        QRCode qr = new QRCode(orderCode, amount, content, qrData, qrLink, transactionId,
                LocalDateTime.now().plusMinutes(VALID_MINUTES));
        issued.put(orderCode, new Issued(qr, false, null));
        return qr;
    }

    @Override
    public PaymentStatus checkPaymentStatus(String orderCode, int amount) {
        Issued entry = issued.get(orderCode);
        if (entry == null) {
            throw new PaymentException("No QR code was issued for order " + orderCode + ".");
        }
        QRCode qr = entry.qr();
        if (entry.paid()) {
            return new PaymentStatus(PaymentState.PAID, qr.transactionId(), qr.amount(), qr.content(), entry.paidAt());
        }
        return PaymentStatus.of(LocalDateTime.now().isAfter(qr.expiresAt()) ? PaymentState.EXPIRED : PaymentState.PENDING);
    }

    @Override
    public boolean isDemo() {
        return true;
    }

    @Override
    public void markPaid(String orderCode) {
        Issued entry = issued.get(orderCode);
        if (entry == null || LocalDateTime.now().isAfter(entry.qr().expiresAt())) {
            throw new PaymentException("The QR code of order " + orderCode + " does not exist or has expired.");
        }
        issued.put(orderCode, new Issued(entry.qr(), true, LocalDateTime.now()));
    }

    /**
     * Builds a standard EMVCo / NAPAS 247 VietQR dynamic payload with TLV fields and CRC-16/CCITT-FALSE.
     */
    private String buildVietQRPayload(int amount, String content) {
        String beneficiaryOrg = tlv("00", bankBin) + tlv("01", accountNumber);
        String merchantAccountInfo = tlv("00", NAPAS_GUID)
                + tlv("01", beneficiaryOrg)
                + tlv("02", SERVICE_ACCOUNT_TRANSFER);

        StringBuilder payload = new StringBuilder();
        payload.append(tlv("00", "01"));                  // Payload Format Indicator
        payload.append(tlv("01", "12"));                  // Point of Initiation Method: Dynamic QR
        payload.append(tlv("38", merchantAccountInfo));   // NAPAS VietQR Merchant Account Info
        payload.append(tlv("53", "704"));                 // Transaction Currency: VND (ISO 4217)
        if (amount > 0) {
            payload.append(tlv("54", Integer.toString(amount))); // Transaction Amount
        }
        payload.append(tlv("58", "VN"));                  // Country Code

        String normalizedContent = normalizeAscii(content);
        if (!normalizedContent.isEmpty()) {
            if (normalizedContent.length() > 99) {
                normalizedContent = normalizedContent.substring(0, 99);
            }
            payload.append(tlv("62", tlv("08", normalizedContent))); // Additional Data: Purpose
        }

        payload.append("6304");                           // CRC Tag + Length (04)
        payload.append(crc16CcittFalse(payload.toString()));
        return payload.toString();
    }

    private static String tlv(String tag, String value) {
        int byteLength = value.getBytes(StandardCharsets.UTF_8).length;
        if (byteLength > 99) {
            throw new IllegalArgumentException("EMVCo TLV value exceeds 99 bytes for tag " + tag);
        }
        return tag + String.format("%02d", byteLength) + value;
    }

    private static String normalizeAscii(String text) {
        if (text == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D');
        return decomposed.replaceAll("[^\\x20-\\x7E]", "").trim();
    }

    private static String crc16CcittFalse(String input) {
        int crc = 0xFFFF;
        for (byte b : input.getBytes(StandardCharsets.UTF_8)) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                crc = (crc & 0x8000) != 0 ? ((crc << 1) ^ 0x1021) : (crc << 1);
                crc &= 0xFFFF;
            }
        }
        return String.format("%04X", crc);
    }

    private static String renderQrPngDataUrl(String qrData) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name());
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 4);

            BitMatrix matrix = new QRCodeWriter().encode(qrData, BarcodeFormat.QR_CODE, QR_IMAGE_SIZE, QR_IMAGE_SIZE, hints);
            int width = matrix.getWidth();
            int height = matrix.getHeight();
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    image.setRGB(x, y, matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (WriterException | IOException e) {
            throw new PaymentException("Unable to render the VietQR code image: " + e.getMessage());
        }
    }
}
