package com.redxun.dmp.control;

import com.redxun.dmp.service.LoadDynamicInterfaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/24
 */
@RequestMapping("/dynamicInterface")
@RestController
public class LoadDynamicInterfaceControl {

    @Autowired
    private LoadDynamicInterfaceService loadDynamicInterfaceService;

    /**
     * @return 加载接口
     */
    @PostMapping("/loadInterface")
    public Object loadInterface() {
        return loadDynamicInterfaceService.loadInterface();
    }
}
