package com.ruoyi.hearttables.domain;

import java.util.concurrent.atomic.AtomicBoolean;

public class RunningChat {
    private final Thread thread;
    private final AtomicBoolean stopped =new AtomicBoolean(false);

    public RunningChat(Thread thread) {
        this.thread = thread;
    }

    public void stop(){
        stopped.set(true);
        thread.interrupt();
    }

    public boolean isStopped(){
        return stopped.get();
    }
}
