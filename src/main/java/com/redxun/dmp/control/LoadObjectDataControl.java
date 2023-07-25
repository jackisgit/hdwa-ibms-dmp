package com.redxun.dmp.control;

import com.redxun.dmp.Entity.ObjectParam;
import com.redxun.dmp.Entity.PointDefinerParam;
import com.redxun.dmp.service.LoadObjectDataService;
import com.redxun.dmp.service.LoadPointDefinerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/19
 */
@RequestMapping("/objectData")
@RestController
public class LoadObjectDataControl {

    @Autowired
    private LoadObjectDataService loadObjectDataService;

    /**
     * @return 查询对象数据列表
     */
    @PostMapping("/listObjectData")
    public Object listObjectData() {
        return loadObjectDataService.loadObjectData(new ObjectParam());
    }
}
