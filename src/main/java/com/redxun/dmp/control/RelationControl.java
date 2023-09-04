package com.redxun.dmp.control;

import com.baomidou.mybatisplus.extension.api.R;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.RelationParam;
import com.redxun.dmp.service.RelationService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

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


    /**
     * 查询关系数据Feign
     *
     * @param param
     * @return
     */
    @RequestMapping("/listRelationDataFeign")
    public Object listRelationDataFeign(@RequestBody RelationParam param) {

        if (StringUtils.isEmpty(param.getProjectId())) {
            return R.failed(BaseDecConstant.PROJECT_ID + "：属性不存在");
        }
        if (!param.getCondition().containsKey(BaseDecConstant.CRITERIA_2)) {
            return R.failed(BaseDecConstant.CRITERIA_2 + "：属性不存在");
        }
        if (((Map) (param.getCondition().get(BaseDecConstant.CRITERIA_2))).size() == 0) {
            return R.failed(BaseDecConstant.CRITERIA_2 + "：参数不能为空jsonObject");
        }
        return relationService.listRelationData(param);
    }
}
