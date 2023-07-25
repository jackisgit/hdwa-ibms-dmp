package com.redxun.dmp.Entity.criteria;


import com.redxun.dmp.Entity.scene.SceneDataValue;

public abstract class MatchBase {
    public abstract boolean match(SceneDataValue item);

    public abstract boolean change();
}
