package com.redxun.dmp.entity.param;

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

    public PointDefinerParam(String groupCode, String projectId, String classCode) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.classCode = classCode;
    }

    public PointDefinerParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public PointDefinerParam() {
    }
}
