package com.redxun.dmp.Entity;


import com.redxun.dmp.Entity.expression.AdvancedExpressionWalker;

import java.util.concurrent.locks.ReentrantLock;

public class WalkerWrapper {
    public AdvancedExpressionWalker walker;
    public ReentrantLock lock;
}
