package com.redxun.dmp.Entity.criteria;


import com.redxun.dmp.Entity.scene.SceneDataObject;

public abstract class CriteriaBase {
    public String type;// default and or not

    public abstract boolean match(SceneDataObject item);
}
