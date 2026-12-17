package com.fulfilment.application.monolith.exception;

import com.fulfilment.application.monolith.stores.StoreException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {

        int statusCode = Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();

        if (exception instanceof StoreException storeException) {
            statusCode = switch (storeException.getErrorType()) {
                case NOT_FOUND -> 404;
                case INVALID_REQUEST -> 400;
            };
        } else if (exception instanceof WebApplicationException webException) {
            statusCode = webException.getResponse().getStatus();
        }

        String message = exception.getMessage() != null
                ? exception.getMessage()
                : "An unexpected error occurred.";

        log.error("API error: {}", message, exception);

        ApiError error = new ApiError(
                exception.getClass().getSimpleName(),
                statusCode,
                message
        );

        return Response.status(statusCode)
                .entity(error)
                .build();
    }
}