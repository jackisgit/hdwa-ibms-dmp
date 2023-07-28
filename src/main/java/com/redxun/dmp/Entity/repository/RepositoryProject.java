package com.redxun.dmp.Entity.repository;

import com.redxun.dmp.utils.LogOfDownload;
import com.redxun.dmp.utils.LogOfRun;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class RepositoryProject {
    public String groupCode;
    public String projectId;
    public RepositoryImpl instance;
    public boolean compute_finish = false;
    public Map<String, String> resourceMap_try = new ConcurrentHashMap<String, String>();
    public Map<String, String> resourceMap_valid = new ConcurrentHashMap<String, String>();
    public Map<String, ConfigRefresh> ConfigRefreshMap = new ConcurrentHashMap<String, ConfigRefresh>();
    public com.redxun.dmp.utils.LogOfRun LogOfRun;
    public List<LogOfRun> LogOfRunList = new CopyOnWriteArrayList<LogOfRun>();
    public List<LogOfRun> SuccessLogOfRunList = new CopyOnWriteArrayList<LogOfRun>();
    public Map<String, List<LogOfDownload>> LogOfDownloadListMap = new ConcurrentHashMap<String, List<LogOfDownload>>();
    public Map<String, List<LogOfDownload>> SuccessLogOfDownloadListMap = new ConcurrentHashMap<String, List<LogOfDownload>>();

    public RepositoryProject(String groupCode, String projectId) {
        this.groupCode = groupCode;
        this.projectId = projectId;
    }

    public void AddLogOfRun(LogOfRun LogOfRun) {
        this.LogOfRun = LogOfRun;
        this.LogOfRunList.add(0, LogOfRun);
        for (int i = this.LogOfRunList.size() - 1; i > 32; i--) {
            this.LogOfRunList.remove(i);
        }
    }

    public void AddSuccessLogOfRun(LogOfRun LogOfRun) {
        this.SuccessLogOfRunList.add(0, LogOfRun);
        for (int i = this.SuccessLogOfRunList.size() - 1; i > 4; i--) {
            this.SuccessLogOfRunList.remove(i);
        }
    }

    public void AddLogOfDownload(String name, LogOfDownload LogOfDownload) {
        List<LogOfDownload> list = this.LogOfDownloadListMap.get(name);
        list.add(0, LogOfDownload);
        for (int i = list.size() - 1; i > 32; i--) {
            list.remove(i);
        }
    }

    public void AddSuccessLogOfDownload(String name, LogOfDownload LogOfDownload) {
        List<LogOfDownload> list = this.SuccessLogOfDownloadListMap.get(name);
        list.add(0, LogOfDownload);
        for (int i = list.size() - 1; i > 4; i--) {
            list.remove(i);
        }
    }
}
