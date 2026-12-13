package com.xalispain.shared.web.error;

public record ApiFieldError(
    String field,
    String message
) {
}
