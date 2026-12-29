package com.architecture.hexagonal.application.model.command.user;

import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PatchUserCommand(
    @NotNull UUID userId,
    String name,
    @Email String email,
    @NotNull PatchField<String> description) {}
