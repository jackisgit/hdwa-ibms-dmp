package com.redxun.dmp.entity.param;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author abao
 * @since 2023/7/18
 * 类型定义数据查询入参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ClassDefinerParam extends BaseParam {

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
