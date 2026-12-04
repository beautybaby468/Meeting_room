package com.example.meetingroom.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果封装（任务书要求：统一封装返回结果）
 *
 * 所有接口返回统一结构：{ code, msg, data }
 * 前端可用统一的方式处理成功与失败。
 */
@Data
public class Result<T> implements Serializable {

    /** 状态码：200 成功，其他失败 */
    private int code;

    /** 提示信息 */
    private String msg;

    /** 返回数据 */
    private T data;

    /** 成功，无数据 */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /** 成功，带数据 */
    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setCode(StatusCode.SUCCESS);
        r.setMsg("操作成功");
        r.setData(data);
        return r;
    }

    /** 成功，自定义消息 */
    public static <T> Result<T> ok(T data, String msg) {
        Result<T> r = ok(data);
        r.setMsg(msg);
        return r;
    }

    /** 失败，指定状态码与消息 */
    public static <T> Result<T> fail(int code, String msg) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }

    /** 失败，默认 500 */
    public static <T> Result<T> fail(String msg) {
        return fail(StatusCode.ERROR, msg);
    }
}
