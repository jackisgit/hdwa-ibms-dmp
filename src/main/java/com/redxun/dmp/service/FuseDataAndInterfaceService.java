package com.redxun.dmp.service;

import com.redxun.dmp.entity.param.InterfaceParam;
import com.redxun.dmp.entity.param.PhysicalParam;
import com.redxun.dmp.entity.repository.PathDataContainer;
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
    private DynamicInterfaceService dynamicInterfaceService;

    /**
     * 融合物理世界数据和动态接口数据
     */
    public Object fuseDataAndApi(InterfaceParam param) {
        log.warn("*********开始融合物理世界数据和动态接口****" + param.getProjectId());
        //加载物理世界数据
        physicalWorldService.loadPhysicalWorld(new PhysicalParam(param.getGroupCode(), param.getProjectId(), param.getRepository()));
        //加载接口融合数据
        dynamicInterfaceService.loadInterface(param);
        //保存到数据容器
        PathDataContainer.projectMap.put(param.getProjectId(), param.getRepository());
        log.warn("*********结束融合物理世界数据和动态接口****" + param.getProjectId());
        return "ok";
    }


    /**
     * 全流程
     */
    public Object allMain(InterfaceParam param) {
        log.warn("*********开始全流程操作****" + param.getProjectId());
        PhysicalParam physicalParam = new PhysicalParam(param.getGroupCode(), param.getProjectId(), param.getRepository());
        //下载物理世界数据
        physicalWorldService.downLoadPhysicalWorld(physicalParam);
        //加载物理世界数据
        physicalWorldService.loadPhysicalWorld(physicalParam);
        //加载接口融合数据
        dynamicInterfaceService.loadInterface(param);
        //保存到数据容器
        PathDataContainer.projectMap.put(param.getProjectId(), param.getRepository());
        log.warn("*********结束全流程操作****" + param.getProjectId());
        return "ok";
    }


}
