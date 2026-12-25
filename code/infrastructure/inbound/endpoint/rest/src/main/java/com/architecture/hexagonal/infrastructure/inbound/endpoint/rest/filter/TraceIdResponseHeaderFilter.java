package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.filter;

import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.constant.RestHeaderNames;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class TraceIdResponseHeaderFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(
      final HttpServletRequest request,
      final HttpServletResponse response,
      final FilterChain filterChain)
      throws ServletException, IOException {
    final String traceId = request.getHeader(RestHeaderNames.TRACE_ID_HEADER);
    if (StringUtils.hasText(traceId)) {
      response.setHeader(RestHeaderNames.TRACE_ID_HEADER, traceId);
    }

    filterChain.doFilter(request, response);
  }
}
