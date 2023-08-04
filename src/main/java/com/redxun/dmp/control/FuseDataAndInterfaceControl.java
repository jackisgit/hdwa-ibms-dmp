package com.redxun.dmp.control;

import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.InterfaceParam;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.service.FuseDataAndInterfaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author abao
 * @since 2023/8/4
 * 融合数据
 */
@RequestMapping("/fuse")
@RestController
public class FuseDataAndInterfaceControl {

    @Autowired
    private FuseDataAndInterfaceService fuseDataAndInterfaceService;

    /**
     * 融合物理世界数据和动态接口数据
     *
     * @return
     */
    @PostMapping("/fuseDataAndApi")
    public Object fuseDataAndApi(@RequestBody Map<String, String> map) {
        InterfaceParam param = new InterfaceParam(map.get(BaseDecConstant.GROUP_CODE), map.get(BaseDecConstant.PROJECT_ID));
        param.setRepository(new RepositoryImpl(param.getGroupCode(), param.getProjectId()));
        return fuseDataAndInterfaceService.fuseDataAndApi(param);
    }

    /**
     * 全流程步骤
     *
     * @return
     */
    @PostMapping("/allMain")
    public Object allMain(@RequestBody Map<String, String> map) {
        InterfaceParam param = new InterfaceParam(map.get(BaseDecConstant.GROUP_CODE), map.get(BaseDecConstant.PROJECT_ID));
        param.setRepository(new RepositoryImpl(param.getGroupCode(), param.getProjectId()));
        return fuseDataAndInterfaceService.allMain(param);
    }
}
