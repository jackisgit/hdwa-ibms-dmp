package com.redxun.dmp.entity.param;

import com.redxun.dmp.entity.repository.RepositoryImpl;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author abao
 * @since 2023/7/18
 * 物理世界查询入参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class PhysicalParam extends BaseParam {

    /**
     * 数据仓库
     */
    private RepositoryImpl repository;

    public PhysicalParam(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public PhysicalParam(String groupCode, String projectId, RepositoryImpl repository) {
        this.groupCode = groupCode;
        this.projectId = projectId;
        this.repository = repository;
    }

    public PhysicalParam() {
    }
}
