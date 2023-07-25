package com.redxun.dmp.control;

import com.baomidou.mybatisplus.extension.api.R;
import com.redxun.dmp.Entity.RelationParam;
import com.redxun.dmp.service.LoadRelationService;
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
public class LoadRelationControl {

    @Autowired
    private LoadRelationService loadRelationService;

    /**
     * @return 查询关系数据列表
     */
    @PostMapping("/listRelation")
    public Object listPointDefinerData() {
        return loadRelationService.loadRelationData(new RelationParam());
    }
}
