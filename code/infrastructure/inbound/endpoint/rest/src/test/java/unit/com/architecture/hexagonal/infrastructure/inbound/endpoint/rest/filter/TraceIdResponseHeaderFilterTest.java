package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.filter;

import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.constant.RestHeaderNames;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TraceIdResponseHeaderFilterTest {

  @Mock private HttpServletRequest request;
  @Mock private HttpServletResponse response;
  @Mock private FilterChain filterChain;
  @InjectMocks private TraceIdResponseHeaderFilter filter;

  @Test
  void shouldEchoRequestTraceIdInResponse() throws Exception {
    final String traceId = "4bf92f3577b34da6a3ce929d0e0e4736";
    Mockito.when(request.getHeader(RestHeaderNames.TRACE_ID_HEADER)).thenReturn(traceId);

    filter.doFilter(request, response, filterChain);

    Mockito.verify(response).setHeader(RestHeaderNames.TRACE_ID_HEADER, traceId);
    Mockito.verify(filterChain).doFilter(request, response);
  }

  @Test
  void shouldNotReplaceServerTraceIdWhenRequestHeaderIsMissing() throws Exception {
    Mockito.when(request.getHeader(RestHeaderNames.TRACE_ID_HEADER)).thenReturn(null);

    filter.doFilter(
        request,
        response,
        (servletRequest, servletResponse) ->
            response.setHeader(RestHeaderNames.TRACE_ID_HEADER, "server-trace"));

    Mockito.verify(response).setHeader(RestHeaderNames.TRACE_ID_HEADER, "server-trace");
    Mockito.verifyNoMoreInteractions(response);
  }
}
