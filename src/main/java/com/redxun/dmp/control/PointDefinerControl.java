package com.redxun.dmp.control;

import com.baomidou.mybatisplus.extension.api.R;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.PointDefinerParam;
import com.redxun.dmp.service.PointDefinerService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/18
 * 点位定义数据
 */
@RequestMapping("/pointDefiner")
@RestController
public class PointDefinerControl {

    @Autowired
    private PointDefinerService pointDefinerService;

    /**
     * 加载点位定义数据
     *
     * @return
     */
    @PostMapping("/loadPointDefiner")
    public Object loadPointDefiner(@RequestBody PointDefinerParam param) {
        return pointDefinerService.loadPointDefiner(param);
    }


    /**
     * 查询点位定义数据
     *
     * @param param
     * @return
     */
    @RequestMapping("/listPointDefiner")
    public Object listPointDefiner(@RequestBody PointDefinerParam param) {
        return pointDefinerService.listPointDefiner(param);
    }


    /**
     * 查询点位定义数据Feign
     *
     * @param param
     * @return
     */
    @RequestMapping("/listPointDefinerFeign")
    public Object listPointDefinerFeign(@RequestBody PointDefinerParam param) {
        if (StringUtils.isEmpty(param.getProjectId())) {
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }
        if (param.getCondition().size() == 0) {
            return R.failed(BaseDecConstant.CONDITION + BaseDecConstant.THE_PARAMETER_CANNOT_BE_AN_EMPTY_JSON_OBJECT);
        }
        return pointDefinerService.listPointDefiner(param);
    }
}
