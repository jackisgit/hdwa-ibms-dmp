package com.redxun.dmp.entity.param;

import com.alibaba.fastjson.JSONObject;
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

    /**
     * 条件
     */
    private JSONObject condition;

    public ObjectParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public ObjectParam(String groupCode, String projectId, JSONObject condition) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.condition = condition;
    }

    public ObjectParam() {
    }
}
