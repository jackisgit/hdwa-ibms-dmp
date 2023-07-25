package com.redxun.dmp.Entity.criteria;


import com.redxun.dmp.Entity.scene.SceneDataObject;

import java.util.List;

public class Criteria_or extends CriteriaBase {
    public List<CriteriaBase> criteriaList;

    public Criteria_or() {
        this.type = "or";
    }

    public boolean match(SceneDataObject item) {
        for (CriteriaBase criteria : this.criteriaList) {
            if (criteria.match(item)) {
                return true;
            }
        }
        return false;
    }
}
