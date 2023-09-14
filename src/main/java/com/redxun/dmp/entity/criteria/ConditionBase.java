package com.redxun.dmp.entity.criteria;


import com.redxun.dmp.entity.scene.SceneDataObject;

/**
 * @author abao
 * @since 2023/7/18
 * 查询条件父类
 */
public abstract class ConditionBase {
    /**
     * 条件类型
     */
    public String type;

    /**
     * 匹配方法
     *
     * @param item
     * @return
     */
    public abstract boolean match(SceneDataObject item);
}
