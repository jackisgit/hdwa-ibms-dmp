package com.redxun.dmp.Entity.scene;

import lombok.Data;

/**
 * @author abao
 * @since 2023/7/25
 */
@Data
public class SceneObject {
    public SceneProperty[] propertyList;
    public String allow_pass = "1";

}
