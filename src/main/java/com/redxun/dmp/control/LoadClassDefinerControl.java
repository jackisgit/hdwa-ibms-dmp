package com.redxun.dmp.control;

import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.service.LoadClassDefinerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/18
 */
@RequestMapping("/classDefiner")
@RestController
public class LoadClassDefinerControl {

    @Autowired
    private LoadClassDefinerService loadClassDataService;

    /**
     * @return 查询类型定义数据列表
     */
    @PostMapping("/listClassDefiner")
    public Object listClassDefinerData() {
        return loadClassDataService.loadClassDefinerData(new ClassDefinerParam());
    }
}
