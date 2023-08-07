package com.redxun.dmp.control;

import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.InterfaceParam;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.service.DynamicInterfaceAndMergeDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author abao
 * @since 2023/7/24
 * 动态接口融合数据
 */
@RequestMapping("/interfaceAndMerge")
@RestController
public class DynamicInterfaceAndMergeDataControl {

    @Autowired
    private DynamicInterfaceAndMergeDataService dynamicInterfaceAndMergeDataService;

    /**
     * @return 加载动态接口融合数据
     */
    @PostMapping("/loadInterfaceAndMergeData")
    public Object loadInterface(@RequestBody Map<String, String> map) {
        InterfaceParam param = new InterfaceParam(map.get(BaseDecConstant.GROUP_CODE), map.get(BaseDecConstant.PROJECT_ID));
        param.setRepository(new RepositoryImpl(param.getGroupCode(), param.getProjectId()));
        return dynamicInterfaceAndMergeDataService.loadInterfaceAndMergeData(param);
    }
}
