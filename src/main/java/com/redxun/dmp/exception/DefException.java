package com.redxun.dmp.exception;

import java.util.List;

/**
 * 自定义的异常类
 *
 * @author abao
 * @since 2023/7/24
 */
public class DefException extends Exception {

    public List<ItemException> itemList;

    public DefException(List<ItemException> itemList) {
        this.itemList = itemList;
    }

    /**
     * 获取消息信息
     *
     * @return 消息的字符串形式
     */
    @Override
    public String getMessage() {
        StringBuilder sb = new StringBuilder();
        for (ItemException itemException : itemList) {
            sb.append("\n");
            sb.append("路径: ").append(itemException.path).append("\t类型: ").append(itemException.type).append("\t内容: ").append(itemException.content);
        }
        return sb.toString();
    }

}
