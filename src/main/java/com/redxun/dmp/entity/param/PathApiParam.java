package com.redxun.dmp.entity.param;

import com.alibaba.fastjson.JSONArray;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author abao
 * @since 2023/8/3
 * 路径查询接口入参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class PathApiParam extends BaseParam {

    /**
     * 接口路径
     */
    private JSONArray path;

    public PathApiParam(String groupCode, String projectId, JSONArray path) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.path = path;
    }

    public PathApiParam(String projectId, JSONArray path) {
        this.projectId = projectId;
        this.path = path;
    }

    public PathApiParam() {
    }
}
