package com.redxun.dmp.control;

import com.redxun.dmp.service.LoadPhysicalWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/25
 * 加载物理世界
 */
@RequestMapping("/physicalWorld")
@RestController
public class LoadPhysicalWorldControl {

    @Autowired
    private LoadPhysicalWorldService loadPhysicalWorldService;

    /**
     * @return 查询关系数据列表
     */
    @PostMapping("/loadPhysicalWorld")
    public Object loadPhysicalWorld() {
        return loadPhysicalWorldService.loadPhysicalWorld();
    }
}
