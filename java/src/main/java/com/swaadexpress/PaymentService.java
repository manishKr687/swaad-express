package com.swaadexpress;

import java.util.Map;
import java.util.zip.CRC32;
import org.springframework.stereotype.Service;

/** Fake payment gateway. No real money moves. */
@Service
public class PaymentService {

  public Map<String, Object> pay(double amount, String upiId) {
    if (upiId == null || !upiId.contains("@")) {
      return Map.of("ok", false, "reason", "invalid UPI ID");
    }
    CRC32 crc = new CRC32();
    crc.update((amount + ":" + upiId).getBytes());
    String ref = String.format("FAKE-%05d", crc.getValue() % 100000);
    return Map.of(
        "ok",
        true,
        "amount",
        amount,
        "reference",
        ref,
        "keyUsed",
        AppConfig.PAYMENT_API_KEY.substring(0, 10) + "...");
  }
}
