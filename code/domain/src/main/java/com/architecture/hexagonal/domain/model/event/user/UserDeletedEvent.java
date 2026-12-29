package com.architecture.hexagonal.domain.model.event.user;

import java.util.UUID;
import lombok.Builder;

@Builder
public record UserDeletedEvent(UUID userId, String name, String description, String email) {}
