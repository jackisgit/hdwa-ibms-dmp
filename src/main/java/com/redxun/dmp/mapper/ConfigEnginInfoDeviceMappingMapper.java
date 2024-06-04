package com.redxun.dmp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.redxun.dmp.entity.config.ConfigEnginInfoEquipMapping;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通用数据字典表数据库访问层
 *
 * @author abao
 * @since 2024/5/27
 */
@Mapper
public interface ConfigEnginInfoDeviceMappingMapper extends BaseMapper<ConfigEnginInfoEquipMapping> {
}
