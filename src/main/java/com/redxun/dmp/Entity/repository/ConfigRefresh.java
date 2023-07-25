package com.redxun.dmp.Entity.repository;

import java.util.Date;

public class ConfigRefresh {
    public boolean enable;
    public long interval_second;
    public Date last_refresh;

    public ConfigRefresh(boolean enable, long interval_second) {
        this.enable = enable;
        this.interval_second = interval_second;
    }
}
