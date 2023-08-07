package com.redxun.dmp.entity.param;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @author abao
 * @since 2023/7/19
 * 点位定义查询入参数
 */
@Data
public class PointDefinerParam {

    /**
     * 集团编码
     */
    private String groupCode;


    /**
     * 项目id
     */
    private String projectId;


    /**
     * 类型编码
     */
    private String classCode;

    /**
     * 条件
     */
    private JSONObject condition;

    public PointDefinerParam(String groupCode, String projectId, String classCode) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.classCode = classCode;
    }

    public PointDefinerParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public PointDefinerParam(String groupCode, String projectId, String classCode, JSONObject condition) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.classCode = classCode;
        this.condition = condition;
    }

    public PointDefinerParam() {
    }
}
