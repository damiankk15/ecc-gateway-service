package com.ecc.gateway.exception.testcase;

import static com.ecc.gateway.support.Outcome.returned;
import static com.ecc.gateway.support.Outcome.thrown;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import com.ecc.gateway.dto.ApiError;
import com.ecc.gateway.dto.ApiResponse;
import com.ecc.gateway.dto.ApiResponseStatus;
import com.ecc.gateway.support.Outcome;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import lombok.Builder;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.support.ParameterDeclarations;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.MethodNotAllowedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;

@Builder
public record ApiErrorHandleTestCase(
    // input
    ServerWebExchange exchange,
    Throwable exception,
    // expected results
    Outcome<Void> expectedOutcome,
    HttpStatus expectedStatus,
    List<ApiResponse<?>> expectedWrittenBodies
) {
    private static final String JOBS_URL_V = "http://ecc-api.local/api/jobs";
    private static final String UNKNOWN_URL_V = "http://ecc-api.local/api/unknown";
    private static final String UNEXPECTED_R = "Unexpected failure";
    private static final String BAD_REQUEST_REASON_V = "Request is not valid";

    private static final ApiResponse<Object> NOT_FOUND_RESPONSE_V = ApiResponse.error(
        ApiResponseStatus.NOT_FOUND_ERROR,
        List.of(new ApiError("NOT_FOUND", "Resource not found", null))
    );

    private static final ApiResponse<Object> INTERNAL_ERROR_RESPONSE_V = ApiResponse.error(
        ApiResponseStatus.INTERNAL_ERROR,
        List.of(new ApiError("INTERNAL_ERROR", "Unexpected error", null))
    );

    public static class ArgumentsProvider implements org.junit.jupiter.params.provider.ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ParameterDeclarations parameters, ExtensionContext context) {
            return Stream.of(
                // negative test cases
                argumentSet("Exception after response was committed", committedResponseTestCase()),

                // positive test cases
                argumentSet("Unexpected exception", unexpectedExceptionTestCase()),
                argumentSet("Status exception with a server error status", serverErrorStatusTestCase()),
                argumentSet("Status exception with not found status", notFoundTestCase()),
                argumentSet("Status exception with a reason", badRequestWithReasonTestCase()),
                argumentSet("Status exception without a reason", badRequestWithoutReasonTestCase()),
                argumentSet("Unsupported HTTP method", methodNotAllowedTestCase())
            );
        }
    }

    private static ApiErrorHandleTestCase committedResponseTestCase() {
        ServerWebExchange exchange = exchange(JOBS_URL_V);
        exchange.getResponse().setComplete().block();

        return ApiErrorHandleTestCase.builder()
            .exchange(exchange)
            .exception(new IllegalStateException(UNEXPECTED_R))
            .expectedOutcome(thrown(IllegalStateException.class, UNEXPECTED_R))
            .expectedWrittenBodies(List.of())
            .build();
    }

    private static ApiErrorHandleTestCase unexpectedExceptionTestCase() {
        return ApiErrorHandleTestCase.builder()
            .exchange(exchange(JOBS_URL_V))
            .exception(new IllegalStateException(UNEXPECTED_R))
            .expectedOutcome(returned(null))
            .expectedStatus(HttpStatus.INTERNAL_SERVER_ERROR)
            .expectedWrittenBodies(List.of(INTERNAL_ERROR_RESPONSE_V))
            .build();
    }

    private static ApiErrorHandleTestCase serverErrorStatusTestCase() {
        return ApiErrorHandleTestCase.builder()
            .exchange(exchange(JOBS_URL_V))
            .exception(new ResponseStatusException(HttpStatus.BAD_GATEWAY))
            .expectedOutcome(returned(null))
            .expectedStatus(HttpStatus.INTERNAL_SERVER_ERROR)
            .expectedWrittenBodies(List.of(INTERNAL_ERROR_RESPONSE_V))
            .build();
    }

    private static ApiErrorHandleTestCase notFoundTestCase() {
        return ApiErrorHandleTestCase.builder()
            .exchange(exchange(UNKNOWN_URL_V))
            .exception(new ResponseStatusException(HttpStatus.NOT_FOUND))
            .expectedOutcome(returned(null))
            .expectedStatus(HttpStatus.NOT_FOUND)
            .expectedWrittenBodies(List.of(NOT_FOUND_RESPONSE_V))
            .build();
    }

    private static ApiErrorHandleTestCase badRequestWithReasonTestCase() {
        return ApiErrorHandleTestCase.builder()
            .exchange(exchange(JOBS_URL_V))
            .exception(new ResponseStatusException(HttpStatus.BAD_REQUEST, BAD_REQUEST_REASON_V))
            .expectedOutcome(returned(null))
            .expectedStatus(HttpStatus.BAD_REQUEST)
            .expectedWrittenBodies(List.of(invalidRequestResponse(BAD_REQUEST_REASON_V)))
            .build();
    }

    private static ApiErrorHandleTestCase badRequestWithoutReasonTestCase() {
        return ApiErrorHandleTestCase.builder()
            .exchange(exchange(JOBS_URL_V))
            .exception(new ResponseStatusException(HttpStatus.BAD_REQUEST))
            .expectedOutcome(returned(null))
            .expectedStatus(HttpStatus.BAD_REQUEST)
            .expectedWrittenBodies(List.of(invalidRequestResponse("Bad Request")))
            .build();
    }

    private static ApiErrorHandleTestCase methodNotAllowedTestCase() {
        return ApiErrorHandleTestCase.builder()
            .exchange(exchange(JOBS_URL_V))
            .exception(new MethodNotAllowedException(HttpMethod.PUT, Set.of(HttpMethod.GET)))
            .expectedOutcome(returned(null))
            .expectedStatus(HttpStatus.METHOD_NOT_ALLOWED)
            .expectedWrittenBodies(List.of(invalidRequestResponse("Supported methods: [GET]")))
            .build();
    }

    private static ApiResponse<Object> invalidRequestResponse(String message) {
        return ApiResponse.error(ApiResponseStatus.VALIDATION_ERROR, List.of(new ApiError("INVALID_REQUEST", message, null)));
    }

    private static ServerWebExchange exchange(String url) {
        return MockServerWebExchange.from(MockServerHttpRequest.get(url));
    }
}
