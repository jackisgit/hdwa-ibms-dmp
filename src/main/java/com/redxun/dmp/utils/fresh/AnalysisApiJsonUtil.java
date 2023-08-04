package com.redxun.dmp.utils.fresh;

import com.redxun.dmp.entity.repository.RepositoryBase;
import com.redxun.dmp.entity.scene.SceneObject;
import com.redxun.dmp.entity.scene.SceneProperty;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/8/1
 * 解析接口对象和属性
 */
public class AnalysisApiJsonUtil {

    /**
     * 解析入口
     *
     * @param repository
     */
    public static void analysisMain(RepositoryBase repository) {
        repository.customobject2host = new ConcurrentHashMap<>(16);
        repository.attachproperty2host = new ConcurrentHashMap<>(16);
        repository.property2customobject = new ConcurrentHashMap<>(16);
        repository.p2walker1 = new ConcurrentHashMap<>(16);
        repository.p2walker2 = new ConcurrentHashMap<>(16);
        analysisObject(repository, null, repository.sceneObject, false, -1);
    }

    /**
     * 解析对象
     *
     * @param repository
     * @param parentProperty
     * @param object
     * @param soIsSai
     * @param soIndex
     */
    private static void analysisObject(RepositoryBase repository, SceneProperty parentProperty, SceneObject object, boolean soIsSai, int soIndex) {
        if (parentProperty != null) {
            if (soIsSai) {
                repository.staticobject2host.put(object, parentProperty);
                repository.staticobject2index.put(object, soIndex);
            } else {
                repository.customobject2host.put(object, parentProperty);
            }
        }
        for (SceneProperty sp : object.propertyList) {
            analysisProperty(repository, object, null, sp, soIsSai);
        }
    }

    /**
     * 解析属性
     *
     * @param repository
     * @param parentObject
     * @param parentProperty
     * @param property
     * @param soIsSai
     */
    private static void analysisProperty(RepositoryBase repository, SceneObject parentObject, SceneProperty parentProperty, SceneProperty property, boolean soIsSai) {
        if (parentObject != null) {
            if (soIsSai) {
                repository.property2staticobject.put(property, parentObject);
            } else {
                repository.property2customobject.put(property, parentObject);
            }
        }
        if (parentProperty != null) {
            repository.attachproperty2host.put(property, parentProperty);
        }
        if (property.query_attached != null) {
            for (SceneProperty spInner : property.query_attached) {
                analysisProperty(repository, null, property, spInner, false);
            }
        }
        if (property.custom_object != null) {
            analysisObject(repository, property, property.custom_object, false, -1);
        }
        if (property.static_array != null) {
            for (int soIndex = 0; soIndex < property.static_array.length; soIndex++) {
                SceneObject object = property.static_array[soIndex];
                analysisObject(repository, property, object, true, soIndex);
            }
        }
    }
}
