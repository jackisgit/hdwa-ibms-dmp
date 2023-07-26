package com.redxun.dmp.utils;


import com.redxun.dmp.Entity.scene.SceneDataValue;

import java.util.Date;

public class WaitItem {
    public SceneDataValue sdv;
    public Date time;

    public WaitItem(SceneDataValue sdv, Date time) {
        this.sdv = sdv;
        this.time = time;
    }
}
