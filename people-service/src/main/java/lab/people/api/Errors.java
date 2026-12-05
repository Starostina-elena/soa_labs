package lab.people.api;

import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

import lab.people.model.Detail;
import lab.people.model.ErrorData;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class Errors extends ResponseEntityExceptionHandler {
    private static final Logger LOG = Logger.getLogger(Errors.class.getName());
    private static final ResourceBundle MESSAGES = ResourceBundle.getBundle("people-errors");

    @ExceptionHandler(ApiException.class)
    @Nullable
    public ResponseEntity<Object> apiError(ApiException exception, WebRequest request) {
        var error = new ErrorData(exception.getMessage(), exception.getDetails());
        return xmlError(exception, error, HttpHeaders.EMPTY, HttpStatusCode.valueOf(exception.getStatus()), request);
    }

    @ExceptionHandler(RestClientException.class)
    @Nullable
    public ResponseEntity<Object> organizationServiceError(WebRequest request) {
        return apiError(ApiException.unavailable(), request);
    }

    @ExceptionHandler(Exception.class)
    @Nullable
    public ResponseEntity<Object> unexpected(Exception exception, WebRequest request) {
        return handleExceptionInternal(exception, null, HttpHeaders.EMPTY, HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @Override
    @Nullable
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = MESSAGES.getString("invalidXml");
        var error = new ErrorData(message, List.of(new Detail("body", message)));
        return xmlError(exception, error, headers, status, request);
    }

    @Override
    @Nullable
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, @Nullable Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            LOG.log(Level.SEVERE, "Request failed with HTTP " + status.value(), exception);
        }
        String key = "http." + status.value();
        if (!MESSAGES.containsKey(key)) {
            key = status.is5xxServerError() ? "unexpected" : "requestFailed";
        }
        var error = new ErrorData(MESSAGES.getString(key), List.of());
        return xmlError(exception, error, headers, status, request);
    }

    @Nullable
    private ResponseEntity<Object> xmlError(Exception exception, ErrorData error, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var xmlHeaders = new HttpHeaders();
        xmlHeaders.putAll(headers);
        xmlHeaders.setContentType(MediaType.APPLICATION_XML);
        return super.handleExceptionInternal(exception, error, xmlHeaders, status, request);
    }
}
