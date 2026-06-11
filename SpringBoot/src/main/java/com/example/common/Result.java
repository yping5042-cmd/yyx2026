package com.example.common;

/**
 * 统一返回包装类 — 所有接口返回都用这个格式
 * 前端解析：{ code: "200", data: {...}, msg: "请求成功" }
 */
public class Result {
    private String code;   // 状态码，"200"=成功，"500"=错误
    private Object data;   // 返回的数据（可以是任意类型）
    private String msg;    // 提示信息

    // 成功（无数据）
    public static Result success() {
        Result result = new Result();
        result.setCode("200");
        result.setMsg("请求成功");
        return result;
    }

    // 成功（带数据）
    public static Result success(Object data) {
        Result result = new Result();
        result.setCode("200");
        result.setData(data);
        result.setMsg("请求成功");
        return result;
    }

    // 错误（默认 500）
    public static Result error(String msg) {
        Result result = new Result();
        result.setCode("500");
        result.setMsg(msg);
        return result;
    }

    // 错误（自定义状态码）
    public static Result error(String code, String msg) {
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}