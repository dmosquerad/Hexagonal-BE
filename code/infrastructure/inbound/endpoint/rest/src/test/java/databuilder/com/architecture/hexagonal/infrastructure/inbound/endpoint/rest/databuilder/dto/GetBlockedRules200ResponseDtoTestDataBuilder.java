package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseAllOfDataDto;
import java.time.OffsetDateTime;

import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import lombok.Builder;

@Builder
public class GetBlockedRules200ResponseDtoTestDataBuilder {

  @Builder.Default
  private OffsetDateTime date = OffsetDateTime.now(TestTime.FIXED_CLOCK);

  @Builder.Default
  private Integer status = 200;

  @Builder.Default
  private GetBlockedRules200ResponseAllOfDataDto data =
      GetBlockedRules200ResponseAllOfDataDtoTestDataBuilder.builder()
          .build()
          .getBlockedRules200ResponseAllOfDataDto();

  public GetBlockedRules200ResponseDto getBlockedRules200ResponseDto() {
    final GetBlockedRules200ResponseDto response = new GetBlockedRules200ResponseDto();
    response.setDate(date);
    response.setStatus(status);
    response.setData(data);

    return response;
  }
}
