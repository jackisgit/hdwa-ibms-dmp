package com.redxun.dmp.Entity;

import lombok.Data;

/**
 * @author abao
 * @since 2023/7/24
 * 基础对象类
 */
@Data
public class BaseObjectSec {

    /**
     * 基础属性
     */
    private BasePropertySec[] propertyList;

    /**
     * 1表示通过，0表示截断
     */
    private String allowPass;

}
