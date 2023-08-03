package com.redxun.dmp.entity.param;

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

    public ClassDefinerParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public ClassDefinerParam() {

    }
}
