package com.redxun.dmp.control;

import com.redxun.dmp.Entity.param.PointDefinerParam;
import com.redxun.dmp.service.LoadPointDefinerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/18
 */
@RequestMapping("/pointDefiner")
@RestController
public class LoadPointDefinerControl {

    @Autowired
    private LoadPointDefinerService loadPointDefinerService;

    /**
     * @return 查询点位定义数据列表
     */
    @PostMapping("/listPointDefiner")
    public Object listPointDefinerData() {
        return loadPointDefinerService.loadPointDefinerData(new PointDefinerParam());
    }
}
