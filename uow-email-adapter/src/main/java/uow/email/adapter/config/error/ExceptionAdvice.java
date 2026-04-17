package uow.email.adapter.config.error;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import uow.email.adapter.dto.ApiResult;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestControllerAdvice
public class ExceptionAdvice {
    private static final String UNKNOWN_ERROR = "UNKNOWN_ERROR";
    private static final String VALIDATION_FAILED = "VALIDATION_FAILED";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final PropertyNamingStrategies.SnakeCaseStrategy snakeCaseStrategy = new PropertyNamingStrategies.SnakeCaseStrategy();

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ApiResult handleMethodArgumentNotValidException(HttpServletRequest request, MethodArgumentNotValidException ex) {
        BindingResult bindingResult = ex.getBindingResult();
        Map<String, String> map = new HashMap<>(bindingResult.getFieldErrorCount());
        for (FieldError error : bindingResult.getFieldErrors()) {
            String field = error.getField();

            if (bindingResult.getObjectName().endsWith("Request")) {
                field = snakeCaseStrategy.translate(field);
            }

            map.put(field, error.getDefaultMessage());
        }

        logger.warn("{}, 方法参数校验失败：{}。", request.getRequestURI(), map);

        return ApiResult.error(VALIDATION_FAILED, String.format("参数校验失败: %s", map));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ApiResult handleMissingServletRequestParameterException(HttpServletRequest request, MissingServletRequestParameterException ex) {
        logger.info("{}, 缺少必要的参数：{}", request.getRequestURI(), ex.getParameterName());

        return ApiResult.error(VALIDATION_FAILED, String.format("缺少必要的参数：%s。", ex.getParameterName()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ApiResult handleMethodArgumentTypeMismatchException(HttpServletRequest request, MethodArgumentTypeMismatchException ex) {
        logger.info("{}, 参数类型转换失败：{}", request.getRequestURI(), ex.getName());

        return ApiResult.error(VALIDATION_FAILED, String.format("参数类型转换失败：%s。", ex.getName()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ApiResult handleConstraintViolationException(HttpServletRequest request, ConstraintViolationException ex) {
        Set<ConstraintViolation<?>> violations = ex.getConstraintViolations();
        Map<String, String> map = new HashMap<>(violations.size());
        for (ConstraintViolation<?> violation : violations) {
            String[] parts = violation.getPropertyPath().toString().split("\\.");
            if (parts.length > 0) {
                map.put(parts[parts.length - 1], violation.getMessage());
            }
        }

        logger.info("{}, 参数校验失败：{}。", request.getRequestURI(), map);

        return ApiResult.error(VALIDATION_FAILED, String.format("参数校验失败: %s", map));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ApiResult handleHttpMessageNotReadableException(HttpServletRequest request, HttpMessageNotReadableException ex) {
        String body = "";
        int size = 0;
        HttpInputMessage httpInputMessage = ex.getHttpInputMessage();

        try {
            InputStream inputStream = httpInputMessage.getBody();
            byte[] bytes = new byte[inputStream.available()];
            size = inputStream.read(bytes);
            body = new String(bytes);
        } catch (IOException ignored) {
        }

        logger.info("{}, 请求数据非法：body={}, size={}", request.getRequestURI(), body, size, ex);

        return ApiResult.error(UNKNOWN_ERROR, "请求数据非法。");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ApiResult handleHttpMediaTypeNotSupportedException(HttpServletRequest request, HttpMediaTypeNotSupportedException ex) {
        logger.info("{}, 不支持的媒体类型：{}", request.getRequestURI(), ex.getContentType());

        return ApiResult.error(UNKNOWN_ERROR, String.format("不支持的媒体类型：%s。", ex.getContentType()));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    @ResponseBody
    public ApiResult handleHttpRequestMethodNotSupportedException(HttpServletRequest request, HttpRequestMethodNotSupportedException ex) {
        logger.info("{}, 不支持的请求方式：{}", request.getRequestURI(), ex.getMethod());

        return ApiResult.error(UNKNOWN_ERROR, String.format("不支持的请求方式：%s。", ex.getMethod()));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ResponseBody
    public ApiResult handleException(HttpServletRequest request, Exception ex) {
        logger.info("{}, 发生异常：", request.getRequestURI(), ex);

        return ApiResult.error(UNKNOWN_ERROR, "系统发生异常，请联系管理员。");
    }
}
