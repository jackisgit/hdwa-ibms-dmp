package com.redxun.dmp.entity.param;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @author abao
 * @since 2023/7/24
 * 关系查询入参数
 */
@Data
public class RelationParam {

    /**
     * 集团编码
     */
    private String groupCode;


    /**
     * 项目id
     */
    private String projectId;


    /**
     * 图类型编码
     */
    private String graphCode;

    /**
     * 关系编码
     */
    private String relCode;

    /**
     * 条件
     */
    private JSONObject condition;

    public RelationParam(String groupCode, String projectId, String graphCode, String relCode, JSONObject condition) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.graphCode = graphCode;
        this.relCode = relCode;
        this.condition = condition;
    }

    public RelationParam(String groupCode, String projectId, String graphCode, String relCode) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.graphCode = graphCode;
        this.relCode = relCode;
    }

    public RelationParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public RelationParam() {
    }
}
