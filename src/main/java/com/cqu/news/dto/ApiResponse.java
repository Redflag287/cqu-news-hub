package com.cqu.news.dto;

import lombok.Data;

import java.time.LocalDateTime;

/** 统一响应包装，前端只需判断 code。 */
@Data
public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;
    private LocalDateTime timestamp = LocalDateTime.now();

    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.setCode(0);
        r.setMessage("ok");
        r.setData(data);
        return r;
    }

    public static <T> ApiResponse<T> fail(String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.setCode(1);
        r.setMessage(message);
        return r;
    }
}
