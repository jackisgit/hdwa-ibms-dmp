package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.redxun.dmp.entity.repository.PathDataContainer;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.utils.RecursiveUtil;
import com.redxun.dmp.utils.fresh.CalculateApiJsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author abao
 * @since 2023/8/2
 * 路径接口方式查询服务
 */
@Slf4j
@Service
public class PathApiService {


    /**
     * 路径查询
     * @param projectId
     * @param path
     * @return
     */
    public Object post(String projectId, String path) {
        try {
            JSONArray valuePath = JSON.parseArray(path);
            RepositoryImpl repository = PathDataContainer.projectMap.get(projectId);
            if (valuePath.size() == 0) {
                return repository.objectData.toJSON(1);
            }
            Object valueObject = CalculateApiJsonUtil.getValueObject(repository, valuePath);
            // TODO: 2023/8/2
            if (!repository.enable_factor) {
                RecursiveUtil.refreshObject(repository, valueObject);
            }
            return CalculateApiJsonUtil.getValueJson(valueObject);
        } catch (Exception e) {
            log.error("按路径查询接口出现异常" + e);
        }
        return null;
    }

}
