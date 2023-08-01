package com.redxun.dmp.utils;

import com.redxun.dmp.Entity.repository.RepositoryBase;
import com.redxun.dmp.Entity.scene.SceneDataValue;
import com.redxun.dmp.utils.fresh.CalculateApiJsonUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CountDownLatch;

@Slf4j
public class ComputeThread extends Thread {
	RepositoryBase Repository;
	SceneDataValue sv;
	CountDownLatch cdl;

	public ComputeThread(RepositoryBase Repository, SceneDataValue sv, CountDownLatch cdl) {
		super();
		this.Repository = Repository;
		this.sv = sv;
		this.cdl = cdl;
	}

	@Override
	public void run() {
		try {
			CalculateApiJsonUtil.calculateProperty(Repository, sv);
		} catch (Exception e) {
			String message = LogUtil.GetExceptionStackTrace(e);
			try {
				String path = PathUtil.getPropertyPath(Repository, sv.rel_property);
				log.error(path + " " + e.getMessage(), e);
				Repository.log_error(path, message);
			} catch (Exception e1) {
				log.error(e.getMessage(), e);
				Repository.log_error(null, message);
			}
		} finally {
			cdl.countDown();
		}
	}
}