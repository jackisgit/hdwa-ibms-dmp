package com.redxun.dmp.entity.criteria;


import com.redxun.dmp.entity.scene.SceneDataValue;

public abstract class MatchBase {
    public abstract boolean match(SceneDataValue item);

    public abstract boolean change();
}
