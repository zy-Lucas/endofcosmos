package net.endofcosmos.sword.util.music;

import java.util.List;
import java.util.TreeMap;

public class LrcDisplayer implements Runnable {
    private final TreeMap<Integer, List<String>> lrc;
    private final long startTime;
    private final LrcWindow window;

    public LrcDisplayer(TreeMap<Integer, List<String>> lrc, long startTime, LrcWindow window) {
        this.lrc    = lrc;
        this.startTime = startTime;
        this.window = window;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            long now = System.currentTimeMillis() - startTime;
            window.updateLrc(lrc, (int) now);
            try {
                Thread.sleep(5);
            } catch (InterruptedException ie) {
                break;
            }
        }
        window.close();
    }
}