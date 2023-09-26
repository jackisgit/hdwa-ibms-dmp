package com.redxun.dmp.control;

import com.redxun.core.entity.DmpInParam;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.entity.param.ObjectParam;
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
     * 根据classCode类型编码查询类型定义数据 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/getClassDefinerByCodeFeign")
    public Object getClassDefinerByCodeFeign(@RequestBody ClassDefinerParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.getClassDefinerByCodeFeign(dmpInParam);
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
        return dmpFeignClient.listPointDefinerFeign(dmpInParam);
    }


    /**
     * 查询对象数据 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/listObjectDataFeign")
    public Object listObjectDataFeign(@RequestBody PointDefinerParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.listObjectDataFeign(dmpInParam);
    }

    /**
     * 根据id查询对象数据 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/getObjectDataByIdFeign")
    public Object getObjectDataByIdFeign(@RequestBody ObjectParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.getObjectDataByIdFeign(dmpInParam);
    }

    /**
     * 根据id数组批量查询对象数据 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/listObjectDataByIdsFeign")
    public Object listObjectDataByIdsFeign(@RequestBody ObjectParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.listObjectDataByIdsFeign(dmpInParam);
    }

    /**
     * 根据关系查询对象 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/listObjectDataByRelationFeign")
    public Object listObjectDataByRelationFeign(@RequestBody ObjectParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.listObjectDataByRelationFeign(dmpInParam);
    }

    /**
     * 查询关系数据 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/listRelationDataFeign")
    public Object listRelationDataFeign(@RequestBody ObjectParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.listRelationDataFeign(dmpInParam);
    }

    /**
     * 消息通知 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/sendSdkPullDataMgsFeign")
    public Object sendSdkPullDataMgsFeign(@RequestBody ObjectParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.sendSdkPullDataMgsFeign(dmpInParam);
    }


    /**
     * 查询照明回路数据，附加配电箱和照明模块关系数据 feignTest
     *
     * @param param
     * @return
     */
    @PostMapping("/listLightingCircuitByIdsFeign")
    public Object listLightingCircuitByIdsFeign(@RequestBody ObjectParam param) {
        DmpInParam dmpInParam = new DmpInParam();
        BeanUtils.copyProperties(param, dmpInParam);
        return dmpFeignClient.listLightingCircuitByIdsFeign(dmpInParam);
    }


}
