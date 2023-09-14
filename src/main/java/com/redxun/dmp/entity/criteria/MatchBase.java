package com.redxun.dmp.entity.criteria;


import com.redxun.dmp.entity.scene.SceneDataValue;

/**
 * @author abao
 * @since 2023/8/4
 * 匹配类父类
 */
public abstract class MatchBase {
    /**
     * 匹配方法
     *
     * @param item
     * @return
     */
    public abstract boolean match(SceneDataValue item);

    /**
     * 修改方法
     *
     * @return
     */
    public abstract boolean change();
}
