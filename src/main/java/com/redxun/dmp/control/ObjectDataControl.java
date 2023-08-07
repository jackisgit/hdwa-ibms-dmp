package com.redxun.dmp.control;

import com.redxun.dmp.entity.param.ObjectParam;
import com.redxun.dmp.service.ObjectDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/19
 * 对象数据
 */
@RequestMapping("/objectData")
@RestController
public class ObjectDataControl {

    @Autowired
    private ObjectDataService objectDataService;

    /**
     * 加载对象数据
     *
     * @return
     */
    @PostMapping("/loadObjectData")
    public Object loadObjectData(@RequestBody ObjectParam param) {
        return objectDataService.loadObjectData(param);
    }

    /**
     * 查询对象数据
     *
     * @param param
     * @return
     */
    @PostMapping("/listObjectData")
    public Object listObjectData(@RequestBody ObjectParam param) {
        return objectDataService.listObjectData(param);
    }

}
