package com.architecture.hexagonal.application.model.vo.email;

import java.util.Set;
import lombok.Builder;

@Builder
public record EmailBlockRules(
    Set<String> email,
    Set<String> host,
    Set<String> tld,
    Set<String> domain,
    Set<String> username) {}
