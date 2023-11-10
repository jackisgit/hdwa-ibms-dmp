package com.redxun.dmp.entity.param;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @author abao
 * @since 2023/7/18
 * 类型定义数据查询入参数
 */
@Data
public class ClassDefinerParam {

    /**
     * 集团编码
     */
    private String groupCode;


    /**
     * 项目id
     */
    private String projectId;

    /**
     * 类型
     */
    private String classCode;

    /**
     * ibms
     */
    private boolean ibms;

    /**
     * 条件
     */
    private JSONObject condition = new JSONObject();

    public ClassDefinerParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public ClassDefinerParam(String groupCode, String projectId, JSONObject condition) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.condition = condition;
    }

    public ClassDefinerParam() {

    }
}
