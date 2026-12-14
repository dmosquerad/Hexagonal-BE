package com.architecture.hexagonal.domain.model.vo.idempotency;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import lombok.Builder;
import lombok.NonNull;

@Builder
public record IdempotencyRequest(
    @NonNull UUID idempotencyId, String method, String path, RequestBody body) {

  public String fingerprint() {
    try {
      final MessageDigest digest = MessageDigest.getInstance("SHA-256");
      updateDigest(digest, method + " " + path);
      updateDigest(digest, body.email());
      updateDigest(digest, body.name());
      return HexFormat.of().formatHex(digest.digest());
    } catch (final NoSuchAlgorithmException failure) {
      throw new IllegalStateException("SHA-256 is not available", failure);
    }
  }

  private static void updateDigest(final MessageDigest digest, final String value) {
    if (value == null) {
      digest.update((byte) 0);
      return;
    }
    digest.update((byte) 1);
    final byte[] valueBytes = value.getBytes(StandardCharsets.UTF_8);
    digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(valueBytes.length).array());
    digest.update(valueBytes);
  }

  @Builder
  public record RequestBody(String email, String name) {}
}
