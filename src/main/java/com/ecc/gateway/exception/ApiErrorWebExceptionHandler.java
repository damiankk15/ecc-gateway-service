package com.ecc.gateway.exception;

import com.ecc.gateway.dto.ApiError;
import com.ecc.gateway.dto.ApiResponse;
import com.ecc.gateway.dto.ApiResponseStatus;
import com.ecc.gateway.web.ApiResponseWriter;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Catch-all {@link ErrorWebExceptionHandler} that gives every exception not handled more specifically an {@link ApiResponse} error body, replacing
 * Spring Boot's default error handler (which backs off when a bean of this type exists). It runs last (order {@code -1}), after
 * {@link RouteFailureExceptionHandler} and {@link DownstreamUnavailableExceptionHandler}.
 *
 * @author Damian Kuras
 * @version 1.0
 * @since 0.0.1-SNAPSHOT
 */
@Component
@Order(-1)
public class ApiErrorWebExceptionHandler implements ErrorWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiErrorWebExceptionHandler.class);

    private static final ApiResponse<Object> NOT_FOUND_RESPONSE = ApiResponse.error(
        ApiResponseStatus.NOT_FOUND_ERROR,
        List.of(new ApiError("NOT_FOUND", "Resource not found", null))
    );

    private static final ApiResponse<Object> INTERNAL_ERROR_RESPONSE = ApiResponse.error(
        ApiResponseStatus.INTERNAL_ERROR,
        List.of(new ApiError("INTERNAL_ERROR", "Unexpected error", null))
    );

    private final ApiResponseWriter apiResponseWriter;

    /**
     * Creates a new {@link ApiErrorWebExceptionHandler} that writes response bodies with the given {@link ApiResponseWriter}.
     *
     * @param apiResponseWriter writer used to serialize the {@link ApiResponse} error body
     */
    public ApiErrorWebExceptionHandler(ApiResponseWriter apiResponseWriter) {
        this.apiResponseWriter = apiResponseWriter;
    }

    /**
     * Writes an {@link ApiResponse} error body with the exception's own status if it's an {@link ErrorResponse}, or {@code 500} otherwise, unless
     * the response is already committed, in which case {@code exception} is passed on.
     *
     * @param exchange the current exchange
     * @param exception the exception to handle
     * @return a {@link Mono} completing when the response is written, or failing with {@code exception} when the response is already committed
     */
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable exception) {
        ServerHttpResponse response = exchange.getResponse();

        if (response.isCommitted()) {
            return Mono.error(exception);
        }

        if (exception instanceof ErrorResponse errorResponse && errorResponse.getStatusCode().is4xxClientError()) {
            log.debug("Request rejected: {}", exception.getMessage());

            response.setStatusCode(errorResponse.getStatusCode());

            return apiResponseWriter.write(response, clientErrorBody(errorResponse));
        }

        log.error("Unhandled exception for {} {}", exchange.getRequest().getMethod(), exchange.getRequest().getPath(), exception);

        response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);

        return apiResponseWriter.write(response, INTERNAL_ERROR_RESPONSE);
    }

    /**
     * Builds the error body for a client error. A {@code 404} gets the same body as {@link RouteFailureExceptionHandler}'s; any other client error
     * uses the exception's detail message, falling back to the status's reason phrase when it has none.
     *
     * @param errorResponse the exception, as an {@link ErrorResponse} with a {@code 4xx} status
     * @return the error body matching the exception's status
     */
    private ApiResponse<Object> clientErrorBody(ErrorResponse errorResponse) {
        HttpStatusCode status = errorResponse.getStatusCode();

        if (status.value() == HttpStatus.NOT_FOUND.value()) {
            return NOT_FOUND_RESPONSE;
        }

        String detail = errorResponse.getBody().getDetail();
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        String message = detail != null ? detail : knownStatus != null ? knownStatus.getReasonPhrase() : "Invalid request";

        return ApiResponse.error(ApiResponseStatus.VALIDATION_ERROR, List.of(new ApiError("INVALID_REQUEST", message, null)));
    }
}
