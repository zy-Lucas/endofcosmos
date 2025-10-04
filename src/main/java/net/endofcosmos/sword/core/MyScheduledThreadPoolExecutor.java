package net.endofcosmos.sword.core;

import java.util.concurrent.ScheduledThreadPoolExecutor;

public class MyScheduledThreadPoolExecutor extends ScheduledThreadPoolExecutor {
    public MyScheduledThreadPoolExecutor(int corePoolSize) {
        super(corePoolSize);
    }
}
