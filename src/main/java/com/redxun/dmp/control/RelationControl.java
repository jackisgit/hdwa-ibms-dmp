package com.redxun.dmp.control;

import com.redxun.dmp.entity.param.RelationParam;
import com.redxun.dmp.service.RelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/24
 */
@RequestMapping("/relation")
@RestController
public class RelationControl {

    @Autowired
    private RelationService relationService;

    /**
     * 加载关系数据
     *
     * @return
     */
    @PostMapping("/loadRelationData")
    public Object loadRelationData(@RequestBody RelationParam param) {
        return relationService.loadRelationData(param);
    }


    /**
     * 查询关系数据
     *
     * @param param
     * @return
     */
    @RequestMapping("/listRelationData")
    public Object listRelationData(@RequestBody RelationParam param) {
        return relationService.listRelationData(param);
    }
}
