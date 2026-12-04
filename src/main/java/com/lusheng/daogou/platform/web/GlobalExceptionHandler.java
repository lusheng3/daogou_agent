package com.lusheng.daogou.platform.web;

import com.lusheng.daogou.common.error.BusinessException;
import com.lusheng.daogou.common.error.ErrorCode;
import com.lusheng.daogou.common.error.ErrorResponse;
import com.lusheng.daogou.common.error.FieldErrorDetail;
import com.lusheng.daogou.platform.trace.TraceContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.List;

/**
 * 全局统一异常处理：保证返回稳定错误码与 Trace ID，严禁泄露内部堆栈或 SQL。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex,
            HttpServletRequest request
    ) {
        String traceId = resolveTraceId(request);
        log.warn("Business error code={} path={} message={}", ex.errorCode().name(), request.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(ex.errorCode().httpStatus())
                .header(TraceContext.TRACE_ID_HEADER, traceId)
                .body(new ErrorResponse(
                        ex.errorCode().name(),
                        ex.getMessage(),
                        traceId,
                        ex.details(),
                        Instant.now()
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        List<FieldErrorDetail> details = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> new FieldErrorDetail(err.getField(), err.getDefaultMessage() == null ? "invalid" : err.getDefaultMessage()))
                .toList();
        return buildErrorResponse(ErrorCode.VALIDATION_ERROR, ErrorCode.VALIDATION_ERROR.defaultMessage(), details, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        List<FieldErrorDetail> details = ex.getConstraintViolations().stream()
                .map(v -> new FieldErrorDetail(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return buildErrorResponse(ErrorCode.VALIDATION_ERROR, ErrorCode.VALIDATION_ERROR.defaultMessage(), details, request);
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequestBinding(
            Exception ex,
            HttpServletRequest request
    ) {
        List<FieldErrorDetail> details;
        if (ex instanceof MissingServletRequestParameterException missing) {
            details = List.of(new FieldErrorDetail(missing.getParameterName(), "parameter is required"));
        } else if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            details = List.of(new FieldErrorDetail(mismatch.getName(), "invalid parameter type"));
        } else {
            details = List.of(new FieldErrorDetail("body", "malformed request payload"));
        }
        return buildErrorResponse(ErrorCode.VALIDATION_ERROR, ErrorCode.VALIDATION_ERROR.defaultMessage(), details, request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(ErrorCode.NOT_FOUND, ErrorCode.NOT_FOUND.defaultMessage(), List.of(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnhandledException(
            Exception ex,
            HttpServletRequest request
    ) {
        String traceId = resolveTraceId(request);
        log.error("Unhandled exception type={} path={}", ex.getClass().getName(), request.getRequestURI(), ex);
        return ResponseEntity.status(ErrorCode.INTERNAL_ERROR.httpStatus())
                .header(TraceContext.TRACE_ID_HEADER, traceId)
                .body(new ErrorResponse(
                        ErrorCode.INTERNAL_ERROR.name(),
                        ErrorCode.INTERNAL_ERROR.defaultMessage(),
                        traceId,
                        List.of(),
                        Instant.now()
                ));
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            ErrorCode code,
            String message,
            List<FieldErrorDetail> details,
            HttpServletRequest request
    ) {
        String traceId = resolveTraceId(request);
        return ResponseEntity.status(code.httpStatus())
                .header(TraceContext.TRACE_ID_HEADER, traceId)
                .body(new ErrorResponse(code.name(), message, traceId, details, Instant.now()));
    }

    private String resolveTraceId(HttpServletRequest request) {
        Object attr = request.getAttribute(TraceContext.TRACE_ID_ATTR);
        if (attr instanceof String s && !s.isBlank()) {
            return s;
        }
        return TraceContext.currentTraceId();
    }
}
