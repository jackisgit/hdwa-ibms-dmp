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
        try {
            log.warn(param.getProjectId() + "*********开始下载数据到redis****");
            physicalWorldService.downLoadPhysicalWorld(new PhysicalParam(param.getGroupCode(), param.getProjectId()));
            log.warn(param.getProjectId() + "*********结束下载数据到redis****");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "***下载数据到redis异常");
            return false;
        }
    }

    /**
     * 融合物理世界数据和动态接口数据
     */
    public boolean fuseDataAndApi(InterfaceParam param) {
        try {
            log.warn(param.getProjectId() + "*********开始融合物理世界数据和动态接口****");
            //加载物理世界数据
            param.setRepository(new RepositoryImpl(param.getGroupCode(), param.getProjectId()));
            physicalWorldService.loadPhysicalWorld(new PhysicalParam(param.getGroupCode(), param.getProjectId(), param.getRepository()));
            //加载接口融合数据
            dynamicInterfaceAndMergeDataService.loadInterfaceAndMergeData(param);
            log.warn(param.getProjectId() + "*********结束融合物理世界数据和动态接口****");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "***融合物理世界数据和动态接口异常");
            return false;
        }
    }


    /**
     * 全流程
     */
    public Object allMain(InterfaceParam param) {
        log.warn(param.getProjectId() + "*********开始全流程操作****");
        param.setRepository(new RepositoryImpl(param.getGroupCode(), param.getProjectId()));
        PhysicalParam physicalParam = new PhysicalParam(param.getGroupCode(), param.getProjectId(), param.getRepository());
        //下载物理世界数据
        physicalWorldService.downLoadPhysicalWorld(physicalParam);
        //加载物理世界数据
        physicalWorldService.loadPhysicalWorld(physicalParam);
        //加载接口融合数据
        dynamicInterfaceAndMergeDataService.loadInterfaceAndMergeData(param);
        log.warn(param.getProjectId() + "*********结束全流程操作****");
        return "ok";
    }


}
