package com.redxun.dmp.Entity.repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 */
public class RepositoryContainer {
	public static Map<String, RepositoryImpl> projectMap = new ConcurrentHashMap<>(16);
}
