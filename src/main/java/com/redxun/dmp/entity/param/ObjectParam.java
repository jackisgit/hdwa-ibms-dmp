package com.redxun.dmp.entity.param;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author abao
 * @since 2023/7/18
 * 对象数据查询入参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ObjectParam extends BaseParam {

    /**
     * id
     */
    private String id;

    /**
     * localName
     */
    private String localName;

    /**
     * id集合
     */
    private String[] ids;

    /**
     * 条件
     */
    private JSONObject condition = new JSONObject();

    /**
     * type
     * 0 ggzm
     * 1 yjzm
     */
    private String type;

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
