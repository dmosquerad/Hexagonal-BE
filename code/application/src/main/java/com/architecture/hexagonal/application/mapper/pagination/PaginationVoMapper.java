package com.architecture.hexagonal.application.mapper.pagination;

import com.architecture.hexagonal.application.mapper.config.MapstructConfig;
import com.architecture.hexagonal.application.model.vo.pagination.Pagination;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import org.mapstruct.Mapper;

@Mapper(config = MapstructConfig.class)
public interface PaginationVoMapper {
  PaginationVo toPaginationVo(Pagination pagination);
}
