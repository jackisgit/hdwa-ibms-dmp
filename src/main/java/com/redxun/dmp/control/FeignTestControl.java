package com.redxun.dmp.control;

import com.hdwa.core.entity.DmpInParam;
import com.hdwa.core.feign.DmpFeignClient;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.entity.param.PointDefinerParam;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/8/31
 * 调用测试类
 */
@RestController
@RequestMapping("/feignTest")
public class FeignTestControl {

    @Autowired
    private DmpFeignClient dmpFeignClient;


    /**
     * 查询类型定义数据 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/listClassDefinerFeign")
    public Object listClassDefinerFeign(@RequestBody ClassDefinerParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.listClassDefinerFeign(dmpInParam);
    }

    /**
     * 查询点位定义数据 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/loadPointDefinerFeign")
    public Object loadPointDefinerFeign(@RequestBody PointDefinerParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.listPointDefiner(dmpInParam);
    }
}
