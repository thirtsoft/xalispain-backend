package com.xalispain.shared.web.error;

import com.xalispain.shared.exception.ErrorCode;

import java.time.Instant;
import java.util.List;

public record ApiError(
    Instant timestamp,
    int status,
    ErrorCode code,
    String message,
    String path,
    List<ApiFieldError> errors
) {

    public ApiError {

        errors = errors == null
            ? List.of()
            : List.copyOf(errors);
    }
}
