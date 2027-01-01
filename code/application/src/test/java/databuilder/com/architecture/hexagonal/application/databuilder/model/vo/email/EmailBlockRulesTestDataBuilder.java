package com.architecture.hexagonal.application.databuilder.model.vo.email;

import com.architecture.hexagonal.application.model.vo.email.EmailBlockRules;
import java.util.Set;
import lombok.Builder;

@Builder
public class EmailBlockRulesTestDataBuilder {

  @Builder.Default private Set<String> email = Set.of();

  @Builder.Default private Set<String> host = Set.of();

  @Builder.Default private Set<String> tld = Set.of();

  @Builder.Default private Set<String> domain = Set.of();

  @Builder.Default private Set<String> username = Set.of();

  public EmailBlockRules emailBlockRules() {
    return EmailBlockRules.builder()
        .email(email)
        .host(host)
        .tld(tld)
        .domain(domain)
        .username(username)
        .build();
  }
}
