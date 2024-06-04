package com.redxun.dmp.entity.repository;


import com.redxun.dmp.entity.expression.AdvancedExpressionWalker;

import java.util.concurrent.locks.ReentrantLock;

/**
 * @author abao
 * @since 2023/7/25
 */
public class WalkerWrapper {
    public AdvancedExpressionWalker walker;
    public ReentrantLock lock;
}
