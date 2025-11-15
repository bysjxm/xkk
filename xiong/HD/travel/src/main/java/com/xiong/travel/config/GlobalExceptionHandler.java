package com.xiong.travel.config;

import com.xiong.travel.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolationException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.stream.Collectors;

/**
 * 优化后的全局异常处理器：统一处理Controller层异常，提供更精细的异常处理
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理参数校验异常（@Validated注解触发）
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result handleValidationException(Exception e) {
        String errorMsg;
        if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException ex = (MethodArgumentNotValidException) e;
            errorMsg = ex.getBindingResult().getFieldErrors().stream()
                    .map(fieldError -> fieldError.getField() + "：" + fieldError.getDefaultMessage())
                    .collect(Collectors.joining("；"));
        } else {
            BindException ex = (BindException) e;
            errorMsg = ex.getBindingResult().getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining("；"));
        }

        logger.warn("参数校验失败：{}", errorMsg);
        return Result.paramError(errorMsg);
    }

    /**
     * 处理单参数校验异常（@RequestParam @PathVariable等参数校验）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result handleConstraintViolationException(ConstraintViolationException e) {
        String errorMsg = e.getConstraintViolations().stream()
                .map(violation -> {
                    String path = violation.getPropertyPath().toString();
                    String fieldName = path.contains(".") ? path.substring(path.lastIndexOf(".") + 1) : path;
                    return fieldName + "：" + violation.getMessage();
                })
                .collect(Collectors.joining("；"));

        logger.warn("参数校验失败：{}", errorMsg);
        return Result.paramError(errorMsg);
    }

    /**
     * 处理缺少必要参数异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result handleMissingParameterException(MissingServletRequestParameterException e) {
        String errorMsg = "缺少必要参数：" + e.getParameterName();
        logger.warn(errorMsg);
        return Result.paramError(errorMsg);
    }

    /**
     * 处理JSON解析异常
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        logger.warn("请求体JSON格式错误：{}", e.getMessage());
        return Result.paramError("请求体JSON格式错误，请检查参数格式");
    }

    /**
     * 处理文件大小超限异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        logger.warn("文件上传大小超限：{}", e.getMessage());
        return Result.error("文件大小超过限制，请上传小于10MB的文件");
    }

    /**
     * 处理文件上传异常
     */
    @ExceptionHandler(MultipartException.class)
    public Result handleMultipartException(MultipartException e) {
        logger.warn("文件上传异常：{}", e.getMessage());
        return Result.error("文件上传失败，请检查文件格式或大小");
    }

    /**
     * 处理请求方法不支持异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        logger.warn("请求方法不支持：{}", e.getMessage());
        return Result.error("请求方法不支持，请使用" + e.getSupportedMethods() + "方法");
    }

    /**
     * 处理媒体类型不支持异常
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public Result handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e) {
        logger.warn("媒体类型不支持：{}", e.getMessage());
        return Result.error("不支持的媒体类型，请使用" + e.getSupportedMediaTypes());
    }

    /**
     * 处理404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public Result handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        logger.warn("接口不存在：{} {}", e.getHttpMethod(), e.getRequestURL());
        return Result.notFound("接口不存在：" + request.getRequestURI());
    }

    /**
     * 处理数据库唯一约束冲突异常
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result handleDuplicateKeyException(DuplicateKeyException e) {
        logger.warn("数据重复冲突：{}", e.getMessage());
        return Result.error("数据已存在，请勿重复添加");
    }

    /**
     * 处理数据库约束异常
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public Result handleSQLIntegrityConstraintViolationException(SQLIntegrityConstraintViolationException e) {
        logger.warn("数据库约束异常：{}", e.getMessage());
        return Result.error("数据完整性约束冲突，请检查关联数据");
    }

    /**
     * 处理数据库操作异常
     */
    @ExceptionHandler({DataAccessException.class, SQLException.class})
    public Result handleDataAccessException(Exception e) {
        logger.error("数据库操作异常：", e);
        // 生产环境可以返回更友好的提示
        if (isDevelopment()) {
            return Result.error("数据操作失败：" + e.getMessage());
        } else {
            return Result.error("数据操作失败，请稍后重试");
        }
    }

    /**
     * 处理Redis连接异常
     */
    @ExceptionHandler(RedisConnectionFailureException.class)
    public Result handleRedisConnectionFailureException(RedisConnectionFailureException e) {
        logger.error("Redis连接异常：", e);
        if (isDevelopment()) {
            return Result.error("缓存服务异常：" + e.getMessage());
        } else {
            return Result.error("系统繁忙，请稍后再试");
        }
    }

    /**
     * 处理已知的业务运行时异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result handleIllegalArgumentException(IllegalArgumentException e) {
        logger.warn("参数异常：{}", e.getMessage());
        return Result.paramError(e.getMessage());
    }

    /**
     * 处理已知的业务运行时异常
     */
    @ExceptionHandler(IllegalStateException.class)
    public Result handleIllegalStateException(IllegalStateException e) {
        logger.warn("状态异常：{}", e.getMessage());
        return Result.error(e.getMessage());
    }

    /**
     * 处理自定义业务异常（如果有的话）
     * 如果有自定义业务异常类，可以在这里添加处理
     */
    // @ExceptionHandler(BusinessException.class)
    // public Result handleBusinessException(BusinessException e) {
    //     logger.warn("业务异常：{}", e.getMessage());
    //     return Result.error(e.getCode(), e.getMessage());
    // }

    /**
     * 处理其他运行时异常（兜底处理）
     */
    @ExceptionHandler(RuntimeException.class)
    public Result handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        logger.error("运行时异常，请求路径：{}", request.getRequestURI(), e);
        // 根据环境返回不同信息
        if (isDevelopment()) {
            return Result.error("系统异常：" + e.getMessage());
        } else {
            return Result.error("系统繁忙，请稍后再试");
        }
    }

    /**
     * 处理系统异常（最终兜底）
     */
    @ExceptionHandler(Exception.class)
    public Result handleSystemException(Exception e, HttpServletRequest request) {
        logger.error("系统异常，请求路径：{}", request.getRequestURI(), e);
        // 生产环境隐藏详细错误信息
        if (isDevelopment()) {
            return Result.error("系统异常：" + e.getMessage());
        } else {
            return Result.error("系统繁忙，请稍后再试");
        }
    }

    /**
     * 判断是否为开发环境
     */
    private boolean isDevelopment() {
        try {
            String env = System.getProperty("spring.profiles.active");
            if (env == null) {
                env = System.getenv("SPRING_PROFILES_ACTIVE");
            }
            return "dev".equals(env) || "development".equals(env) || env == null;
        } catch (Exception e) {
            // 如果无法判断环境，默认按开发环境处理
            return true;
        }
    }
}