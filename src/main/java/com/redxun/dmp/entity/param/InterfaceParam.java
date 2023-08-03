package com.redxun.dmp.entity.param;

import com.redxun.dmp.entity.repository.RepositoryImpl;
import lombok.Data;

/**
 * @author abao
 * @since 2023/7/18
 * 接口数据查询入参数
 */
@Data
public class InterfaceParam {

    /**
     * 集团编码
     */
    private String groupCode;


    /**
     * 项目id
     */
    private String projectId;


    /**
     * 数据仓库
     */
    private RepositoryImpl repository;


    public InterfaceParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public InterfaceParam(String groupCode, String projectId, RepositoryImpl repository) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.repository = repository;
    }

    public InterfaceParam() {
    }
}
