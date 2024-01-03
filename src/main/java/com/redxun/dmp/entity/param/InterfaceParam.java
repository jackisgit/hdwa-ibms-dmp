package com.redxun.dmp.entity.param;

import com.redxun.dmp.entity.repository.RepositoryImpl;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author abao
 * @since 2023/7/18
 * 接口数据查询入参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class InterfaceParam extends BaseParam {

    /**
     * 数据仓库
     */
    private RepositoryImpl repository;

    /**
     * config.json位置
     */
    private String path;


    public InterfaceParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public InterfaceParam(String groupCode, String projectId, RepositoryImpl repository) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.repository = repository;
    }

    public InterfaceParam(String groupCode, String projectId, RepositoryImpl repository, String path) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.repository = repository;
        this.path = path;
    }

    public InterfaceParam() {
    }
}
