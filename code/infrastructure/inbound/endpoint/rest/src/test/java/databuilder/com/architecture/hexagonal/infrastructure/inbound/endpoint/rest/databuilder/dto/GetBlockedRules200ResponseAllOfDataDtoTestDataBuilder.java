package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseAllOfDataDto;
import java.util.List;
import lombok.Builder;

@Builder
public class GetBlockedRules200ResponseAllOfDataDtoTestDataBuilder {

  @Builder.Default
  private List<String> email = List.of("test@example.com");

  @Builder.Default
  private List<String> host = List.of("example");

  @Builder.Default
  private List<String> tld = List.of("com");

  @Builder.Default
  private List<String> domain = List.of("example.com");

  @Builder.Default
  private List<String> username = List.of("test");

  public GetBlockedRules200ResponseAllOfDataDto getBlockedRules200ResponseAllOfDataDto() {
    final GetBlockedRules200ResponseAllOfDataDto dataDto =
        new GetBlockedRules200ResponseAllOfDataDto();
    dataDto.setEmail(email);
    dataDto.setHost(host);
    dataDto.setTld(tld);
    dataDto.setDomain(domain);
    dataDto.setUsername(username);

    return dataDto;
  }
}
