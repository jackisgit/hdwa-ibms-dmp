package com.redxun.dmp.entity.criteria;


import com.redxun.dmp.entity.scene.SceneDataObject;

public abstract class CriteriaBase {
    public String type;// default and or not

    public abstract boolean match(SceneDataObject item);
}
