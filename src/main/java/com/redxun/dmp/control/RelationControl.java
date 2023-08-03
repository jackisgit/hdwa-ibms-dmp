package com.redxun.dmp.control;

import com.redxun.dmp.entity.param.RelationParam;
import com.redxun.dmp.service.RelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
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
     * @return 查询关系数据列表
     */
    @PostMapping("/listRelation")
    public Object listPointDefinerData() {
        return relationService.loadRelationData(new RelationParam());
    }
}
