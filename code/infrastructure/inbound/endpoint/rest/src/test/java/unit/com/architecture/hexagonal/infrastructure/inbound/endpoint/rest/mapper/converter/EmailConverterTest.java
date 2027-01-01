package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter;

import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class EmailConverterTest {

  @Test
  void toEmailShouldConvertEmailVoWhenEmailVoIsValid() {
    final EmailVo emailVo = EmailVoTestDataBuilder.builder().build().emailVo();

    final String result = EmailConverter.toEmail(emailVo);

    Assertions.assertThat(result).isEqualTo("test@example.com");
  }

  @Test
  void toEmailShouldReturnEmptyWhenEmailVoIsNull() {
    final String result = EmailConverter.toEmail(null);

    Assertions.assertThat(result).isEmpty();
  }

  @Test
  void toEmailVoShouldConvertEmailWhenEmailIsValid() {
    final EmailVo expected = EmailVoTestDataBuilder.builder().build().emailVo();

    Assertions.assertThat(EmailConverter.toEmailVo("test@example.com")).isEqualTo(expected);
  }

  @Test
  void toOptionalEmailPatchFieldShouldReturnOmittedWhenEmailIsMissingOrBlank() {
    final PatchField<EmailVo> missingEmail = EmailConverter.toOptionalEmailPatchField(null);
    final PatchField<EmailVo> blankEmail = EmailConverter.toOptionalEmailPatchField("  ");

    Assertions.assertThat(missingEmail).isEqualTo(PatchField.omitted());
    Assertions.assertThat(blankEmail).isEqualTo(PatchField.omitted());
  }

  @Test
  void toOptionalEmailPatchFieldShouldWrapEmailWhenPresent() {
    final PatchField<EmailVo> expected =
        PatchField.present(EmailVoTestDataBuilder.builder().build().emailVo());

    Assertions.assertThat(EmailConverter.toOptionalEmailPatchField("test@example.com"))
        .isEqualTo(expected);
  }
}
