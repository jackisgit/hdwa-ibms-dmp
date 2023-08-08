package com.redxun.dmp.kafka;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;


/**
 * @author cgd
 * @Description:消息内容
 * @date 2023年08月07日 9:06 AM
 */
@Data
public class MessageDto {

    @NotBlank(message = "主题不可为空")
    @ApiModelProperty(value = "主题", required = true)
    private String topic;

    @ApiModelProperty(value = "消息内容", required = true)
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
