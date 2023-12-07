package com.redxun.dmp.service;

import com.redxun.dmp.entity.param.InterfaceParam;
import com.redxun.dmp.entity.param.PhysicalParam;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author abao
 * @since 2023/8/4
 * 融合数据服务
 */
@Slf4j
@Service
public class FuseDataAndInterfaceService {

    @Autowired
    private PhysicalWorldService physicalWorldService;

    @Autowired
    private DynamicInterfaceAndMergeDataService dynamicInterfaceAndMergeDataService;


    /**
     * 下载数据
     */
    public boolean downLoadData(InterfaceParam param) {
        return physicalWorldService.downLoadPhysicalWorld(new PhysicalParam(param.getGroupCode(), param.getProjectId()));
    }

    /**
     * 融合物理世界数据和动态接口数据
     */
    public boolean fuseDataAndApi(InterfaceParam param) {
        log.warn(param.getProjectId() + "*********开始融合物理世界数据和动态接口****");
        //加载物理世界数据
        param.setRepository(new RepositoryImpl(param.getGroupCode(), param.getProjectId()));
        boolean flag;
        flag = physicalWorldService.loadPhysicalWorld(new PhysicalParam(param.getGroupCode(), param.getProjectId(), param.getRepository()));
        if (!flag) {
            return false;
        }
        //加载接口融合数据
        flag = dynamicInterfaceAndMergeDataService.loadInterfaceAndMergeData(param);
        if (!flag) {
            return false;
        }
        log.warn(param.getProjectId() + "*********结束融合物理世界数据和动态接口****");
        return true;
    }


    /**
     * 全流程
     */
    public boolean allMain(InterfaceParam param) {
        log.warn(param.getProjectId() + "*********开始全流程操作****");
        param.setRepository(new RepositoryImpl(param.getGroupCode(), param.getProjectId()));
        PhysicalParam physicalParam = new PhysicalParam(param.getGroupCode(), param.getProjectId(), param.getRepository());
        //下载物理世界数据
        boolean flag;
        flag = physicalWorldService.downLoadPhysicalWorld(physicalParam);
        if (!flag) {
            return false;
        }
        //加载物理世界数据
        flag = physicalWorldService.loadPhysicalWorld(physicalParam);
        if (!flag) {
            return false;
        }
        //加载接口融合数据
        flag = dynamicInterfaceAndMergeDataService.loadInterfaceAndMergeData(param);
        if (!flag) {
            return false;
        }
        log.warn(param.getProjectId() + "*********结束全流程操作****");
        return true;
    }


}
