package com.architecture.hexagonal.domain.model.vo.idempotency;

public record IdempotencyRequestSnapshot(
    String method, String path, String body) {}
