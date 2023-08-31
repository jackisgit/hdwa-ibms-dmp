package com.redxun.dmp.control;

import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.service.ClassDefinerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/18
 */
@RequestMapping("/classDefiner")
@RestController
public class ClassDefinerControl {


    @Autowired
    private ClassDefinerService loadClassDataService;

    /**
     * @return 加载类型定义数据
     */
    @PostMapping("/loadClassDefinerData")
    public Object loadClassDefinerData(@RequestBody ClassDefinerParam param) {
        return loadClassDataService.loadClassDefinerData(param);
    }


    /**
     * 查询类型定义数据
     *
     * @param param
     * @return
     */
    @PostMapping("/listClassDefiner")
    public Object listClassDefiner(@RequestBody ClassDefinerParam param) {
        return loadClassDataService.listClassDefiner(param);
    }

    /**
     * 查询类型定义数据Feign
     *
     * @param param
     * @return
     */
    @PostMapping("/listClassDefinerFeign")
    public Object listClassDefinerFeign(@RequestBody ClassDefinerParam param) {
        return loadClassDataService.listClassDefiner(param);
    }
}
