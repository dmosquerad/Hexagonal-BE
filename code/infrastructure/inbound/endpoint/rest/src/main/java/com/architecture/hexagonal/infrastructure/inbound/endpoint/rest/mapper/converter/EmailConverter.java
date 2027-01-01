package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter;

import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import com.architecture.hexagonal.domain.model.vo.email.factory.EmailVoFactory;
import java.util.Objects;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Named;

@UtilityClass
public final class EmailConverter {

  public static final String TO_EMAIL = "toEmail";
  public static final String TO_EMAIL_VO = "toEmailVo";
  public static final String TO_PATCH_EMAIL_VO = "toPatchEmailVo";

  @Named(TO_EMAIL)
  public static String toEmail(final EmailVo email) {
    if (Objects.isNull(email)) {
      return StringUtils.EMPTY;
    }

    return email.getEmail();
  }

  @Named(TO_EMAIL_VO)
  public static EmailVo toEmailVo(final String email) {
    return EmailVoFactory.from(email);
  }

  @Named(TO_PATCH_EMAIL_VO)
  public static PatchField<EmailVo> toOptionalEmailPatchField(final String email) {
    return StringUtils.isBlank(email) ? PatchField.omitted() : PatchField.present(toEmailVo(email));
  }
}
