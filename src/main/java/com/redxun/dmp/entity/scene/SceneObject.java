package com.redxun.dmp.entity.scene;

import lombok.Data;

/**
 * @author abao
 * @since 2023/7/25
 * 场景对象
 */
@Data
public class SceneObject {

    /**
     * 属性集合，一个包含多个对象 为一个整体
     */
    public SceneProperty[] propertyList;
    public String allow_pass = "1";

}
