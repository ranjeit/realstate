package com.realestate.backend.exception;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import com.realestate.backend.dto.ErrorResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.ServletRequestBindingException;
@Slf4j
class GlobalExceptionalHandlerTest {

    private GlobalExceptionalHandler handler;
    private MockHttpServletRequest servletRequest;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionalHandler();

        servletRequest = new MockHttpServletRequest();
        servletRequest.setRequestURI("/api/properties/10");
    }

    private void assertErrorResponse(
            ResponseEntity<Object> response,
            HttpStatus expectedStatus,
            String expectedMessage) {

        assertEquals(expectedStatus, response.getStatusCode());
        assertNotNull(response.getBody());
        assertInstanceOf(ErrorResponseDTO.class, response.getBody());

        ErrorResponseDTO body = (ErrorResponseDTO) response.getBody();

        assertEquals(expectedStatus.value(), body.getStatus());
        assertEquals(expectedMessage, body.getMessage());
        assertEquals("/api/properties/10", body.getPath());
        assertNotNull(body.getTimestamp());
        assertNotNull(body.getError());
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneralException(Exception ex) {

        log.error("Unexpected application error", ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Internal server error");
    }
    // 1. Resource Not Found - 404
    @Test
    void shouldHandleResourceNotFoundException() {

        ResourceNotFoundException exception =
                new ResourceNotFoundException("Property not found");

        ResponseEntity<Object> response =
                handler.handleNotFound(exception, servletRequest);

        assertErrorResponse(
                response,
                HttpStatus.NOT_FOUND,
                "Property not found"
        );
    }

    // 2. Validation errors - 400
    @Test
    void shouldHandleValidationException() throws Exception {

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "propertyRequest");

        bindingResult.addError(
                new FieldError(
                        "propertyRequest",
                        "title",
                        "Title is required"
                )
        );

        Method method = TestController.class.getDeclaredMethod(
                "sampleMethod", String.class
        );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        new org.springframework.core.MethodParameter(method, 0),
                        bindingResult
                );

        ResponseEntity<Object> response =
                handler.handleMethodArgumentNotValid(
                        exception,
                        new HttpHeaders(),
                        HttpStatusCode.valueOf(400),
                        new ServletWebRequest(servletRequest)
                );

        assert response != null;
        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "Validation failed"
        );

        ErrorResponseDTO body = (ErrorResponseDTO) response.getBody();

        assertEquals(
                "Title is required",
                body.getFieldErrors().get("title")
        );
    }

    // 3. Invalid JSON - 400
    @Test
    void shouldHandleInvalidJsonException() {

        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException("Invalid JSON", (org.springframework.http.HttpInputMessage) null);

        ResponseEntity<Object> response =
                handler.handleHttpMessageNotReadable(
                        exception,
                        new HttpHeaders(),
                        HttpStatusCode.valueOf(400),
                        new ServletWebRequest(servletRequest)
                );

        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "Invalid or malformed request body"
        );
    }

    // 4. Missing request parameter - 400
    @Test
    void shouldHandleMissingRequestParameter() {

        MissingServletRequestParameterException exception =
                new MissingServletRequestParameterException("page", "int");

        ResponseEntity<Object> response =
                handler.handleMissingServletRequestParameter(
                        exception,
                        new HttpHeaders(),
                        HttpStatusCode.valueOf(400),
                        new ServletWebRequest(servletRequest)
                );

        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "Missing required parameter: page"
        );
    }

    // 5. Type mismatch - 400
    @Test
    void shouldHandleTypeMismatchException() {

        MethodArgumentTypeMismatchException exception =
                new MethodArgumentTypeMismatchException(
                        "abc",
                        Long.class,
                        "id",
                        null,
                        new IllegalArgumentException("Invalid ID")
                );

        ResponseEntity<Object> response =
                handler.handleTypeMismatch(exception, servletRequest);

        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "invalid value for parameter: id"
        );
    }

    // 6. Request binding errors - 400
    @Test
    void shouldHandleBindingException() {

        ServletRequestBindingException exception =
                new ServletRequestBindingException("Invalid binding");

        ResponseEntity<Object> response =
                handler.handleBindingException(exception, servletRequest);

        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "Invalid request paramters"
        );
    }

    // 7. Data integrity violation - 409
    @Test
    void shouldHandleDataIntegrityViolation() {

        DataIntegrityViolationException exception =
                new DataIntegrityViolationException("Duplicate data");

        ResponseEntity<Object> response =
                handler.handleDataIntegrityViolation(exception, servletRequest);

        assertErrorResponse(
                response,
                HttpStatus.CONFLICT,
                "The request conflicts with existing data"
        );
    }

    // 8. Unsupported HTTP method - 405
    @Test
    void shouldHandleUnsupportedHttpMethod() {

        HttpRequestMethodNotSupportedException exception =
                new HttpRequestMethodNotSupportedException("PATCH");

        ResponseEntity<Object> response =
                handler.handleHttpRequestMethodNotSupported(
                        exception,
                        new HttpHeaders(),
                        HttpStatusCode.valueOf(405),
                        new ServletWebRequest(servletRequest)
                );

        assertErrorResponse(
                response,
                HttpStatus.METHOD_NOT_ALLOWED,
                "HTTP method not supported"
        );
    }

    // 9. Unsupported media type - 415
    @Test
    void shouldHandleUnsupportedMediaType() {

        HttpMediaTypeNotSupportedException exception =
                new HttpMediaTypeNotSupportedException(
                        "Unsupported content type",
                        List.of(MediaType.TEXT_PLAIN)
                );

        ResponseEntity<Object> response =
                handler.handleHttpMediaTypeNotSupported(
                        exception,
                        new HttpHeaders(),
                        HttpStatusCode.valueOf(415),
                        new ServletWebRequest(servletRequest)
                );

        assertErrorResponse(
                response,
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported content type"
        );
    }

    // 10. Authentication failure - 401
    @Test
    void shouldHandleAuthenticationException() {

        BadCredentialsException exception =
                new BadCredentialsException("Bad credentials");

        ResponseEntity<Object> response =
                handler.handleAuthenticationException(exception, servletRequest);

        assertErrorResponse(
                response,
                HttpStatus.UNAUTHORIZED,
                "Authentication is required"
        );
    }

    // 11. Authorization failure - 403
    @Test
    void shouldHandleAccessDeniedException() {

        AccessDeniedException exception =
                new AccessDeniedException("Access denied");

        ResponseEntity<Object> response =
                handler.handleAccessDenied(exception, servletRequest);

        assertErrorResponse(
                response,
                HttpStatus.FORBIDDEN,
                "You do not have permission to access this resource"
        );
    }

    // 12. Unexpected exception - 500
    @Test
    void shouldHandleGeneralException() {

        Exception exception =
                new RuntimeException("Unexpected error");

        ResponseEntity<Object> response =
                handler.handleGeneralException(exception, servletRequest);

        assertErrorResponse(
                response,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected server error occured"
        );
    }

    // Helper controller method for validation testing
    static class TestController {
        public void sampleMethod(String title) {
        }
    }
}
