package com.redxun.dmp.exception;

import lombok.Data;

/**
 * @author abao
 * @since 2023/7/25
 * json 异常类
 */
@Data
public class JsonException extends Exception {

    private String path;
    private String type;
    private String content;

    public JsonException(String path, String type, String content) {
        this.path = path;
        this.type = type;
        this.content = content;
    }
}
