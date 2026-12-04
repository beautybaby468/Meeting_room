package com.example.meetingroom.common;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 全局异常处理器（任务书要求：统一处理全局异常，不向用户暴露异常堆栈）
 *
 * 注意：本项目以 Thymeleaf 页面为主，异常时跳转到错误页并携带提示信息；
 * 若是 Ajax 请求（路径含 /api/），则返回 JSON 格式的 Result。
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务异常 */
    @ExceptionHandler(BusinessException.class)
    public Object handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return buildError(e.getCode(), e.getMessage());
    }

    /** 参数校验异常（@Valid 表单绑定） */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .orElse("参数校验失败");
        return buildError(StatusCode.PARAM_ERROR, msg);
    }

    /** 参数绑定异常 */
    @ExceptionHandler(BindException.class)
    public Object handleBindException(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .orElse("参数格式错误");
        return buildError(StatusCode.PARAM_ERROR, msg);
    }

    /** 约束违反异常 */
    @ExceptionHandler(ConstraintViolationException.class)
    public Object handleConstraintException(ConstraintViolationException e) {
        return buildError(StatusCode.PARAM_ERROR, e.getMessage());
    }

    /** 非法参数异常（如时间格式错误） */
    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleIllegalArgument(IllegalArgumentException e) {
        return buildError(StatusCode.PARAM_ERROR, "参数错误: " + e.getMessage());
    }

    /** 兜底：未知异常 */
    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e) {
        log.error("系统异常", e);
        return buildError(StatusCode.ERROR, "系统繁忙，请稍后重试");
    }

    /** 构造错误结果：Ajax 请求返回 JSON 的 Result，页面请求返回错误页 */
    private Object buildError(int code, String msg) {
        if (isAjax()) {
            return Result.fail(code, msg);
        }
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("code", code);
        mv.addObject("msg", msg);
        return mv;
    }

    /** 判断是否为 Ajax / 接口请求 */
    private boolean isAjax() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return true;  // 非 Web 请求（如异步任务）按接口处理
        }
        HttpServletRequest req = attrs.getRequest();
        String xrw = req.getHeader("X-Requested-With");
        String accept = req.getHeader("Accept");
        String uri = req.getRequestURI();
        return "XMLHttpRequest".equals(xrw)
                || (accept != null && accept.contains("application/json"))
                || uri.contains("/api/") || uri.endsWith("/data");
    }
}
