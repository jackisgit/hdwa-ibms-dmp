package com.redxun.dmp.exception;

/**
 * 自定义的异常类
 *
 * @author abao
 * @since 2023/7/24
 */
public class ItemException extends Exception {
    public String path;
    public String type;
    public String content;

    public ItemException(String path, String type, String content) {
        this.path = path;
        this.type = type;
        this.content = content;
    }
}
