package com.redxun.dmp.control;

import com.redxun.dmp.entity.param.ConfigApiParam;
import com.redxun.dmp.service.ConfigApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2024/1/3
 * 接口控制器
 */
@RequestMapping("/configApi")
@RestController
public class ConfigApiControl {

    @Autowired
    private ConfigApiService configApiService;

    /**
     * 查询sdk接口数据
     *
     * @param param
     * @return
     */
    @PostMapping("/getConfigApi")
    public Object getConfigApi(@RequestBody ConfigApiParam param) {
        return configApiService.getConfigApi(param);
    }
}
