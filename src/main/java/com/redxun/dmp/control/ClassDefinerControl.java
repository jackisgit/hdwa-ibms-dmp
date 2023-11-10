package com.redxun.dmp.control;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.extension.api.R;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.service.ClassDefinerService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author abao
 * @since 2023/7/18
 */
@RequestMapping("/classDefiner")
@RestController
public class ClassDefinerControl {


    @Autowired
    private ClassDefinerService classDefinerService;

    /**
     * @return 加载类型定义数据
     */
    @PostMapping("/loadClassDefinerData")
    public Object loadClassDefinerData(@RequestBody ClassDefinerParam param) {
        return classDefinerService.loadClassDefinerData(param);
    }


    /**
     * 查询类型定义数据
     *
     * @param param
     * @return
     */
    @PostMapping("/listClassDefiner")
    public Object listClassDefiner(@RequestBody ClassDefinerParam param) {
        return classDefinerService.listClassDefiner(param);
    }

    /**
     * 查询类型定义数据Feign
     *
     * @param param
     * @return
     */
    @PostMapping("/listClassDefinerFeign")
    public Object listClassDefinerFeign(@RequestBody ClassDefinerParam param) {
        return classDefinerService.listClassDefiner(param);
    }


    /**
     * 根据classCode类型编码查询类型定义数据Feign
     *
     * @param param
     * @return
     */
    @PostMapping("/getClassDefinerByCodeFeign")
    public Object getClassDefinerByCodeFeign(@RequestBody ClassDefinerParam param) {
        if (StringUtils.isEmpty(param.getProjectId())) {
            return R.failed(BaseDecConstant.PROJECT_ID + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }

        if (StringUtils.isEmpty(param.getClassCode())) {
            return R.failed(BaseDecConstant.CLASS_CODE + BaseDecConstant.ATTRIBUTE_NOT_PRESENT);
        }

        //参数
        param.getCondition().put(BaseDecConstant.CODE, param.getClassCode());
        if (param.isIbms()) {
            param.getCondition().put(BaseDecConstant.IBMS, true);
        }

        Map<String, Object> map = classDefinerService.listClassDefiner(param);
        if (((JSONArray) map.get(BaseDecConstant.DATA)).size() > 0) {
            map.put(BaseDecConstant.DATA, ((JSONArray) map.get(BaseDecConstant.DATA)).get(0));
        }
        return map;
    }
}
