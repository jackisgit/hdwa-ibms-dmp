package com.redxun.dmp.control;

import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.InterfaceParam;
import com.redxun.dmp.entity.param.PhysicalParam;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.entity.repository.RepositoryProject;
import com.redxun.dmp.service.DynamicInterfaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author abao
 * @since 2023/7/24
 */
@RequestMapping("/dynamicInterface")
@RestController
public class DynamicInterfaceControl {

    @Autowired
    private DynamicInterfaceService dynamicInterfaceService;

    /**
     * @return 静态数据和动态接口数据融合
     */
    @PostMapping("/loadInterface")
    public Object loadInterface(@RequestBody Map<String,String> map) {
        InterfaceParam param = new InterfaceParam(map.get(BaseDecConstant.GROUP_CODE), map.get(BaseDecConstant.PROJECT_ID));
        param.setRepository(new RepositoryImpl(new RepositoryProject(param.getGroupCode(), param.getProjectId()), false, false, 1, 1L));
        return dynamicInterfaceService.loadInterface(param);
    }
}
