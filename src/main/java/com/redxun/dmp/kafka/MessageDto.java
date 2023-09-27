package com.redxun.dmp.kafka;

import lombok.Data;


/**
 * @author cgd
 * @Description:消息内容
 * @date 2023年08月07日 9:06 AM
 */
@Data
public class MessageDto {

    /**
     * topic
     */
    private String topic;

    /**
     * 消息内容
     */
    private String message;

    /**
     * 项目id
     */
    private String projectId;

    /**
     * 集团编码
     */
    private String groupCode;

    /**
     * 消息类型
     */
    private String msgType;
}
