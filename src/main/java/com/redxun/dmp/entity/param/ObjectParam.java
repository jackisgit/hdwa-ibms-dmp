package com.redxun.dmp.entity.param;

import lombok.Data;

/**
 * @author abao
 * @since 2023/7/18
 * 对象数据查询入参数
 */
@Data
public class ObjectParam {

    /**
     * 集团编码
     */
    private String groupCode;


    /**
     * 项目id
     */
    private String projectId;

    public ObjectParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public ObjectParam() {
    }
}
