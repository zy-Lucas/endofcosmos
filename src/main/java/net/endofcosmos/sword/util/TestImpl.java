package net.endofcosmos.sword.util;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executor;

public interface TestImpl {
    public String string();

    public List<String> list();

    public Map<String, Integer> map();

    public Set<String> set();

    public String[] stringArray0();

    public String[][][][][][][][] stringArray1();

    public Optional<String> optional();

    public Runnable getRunnable();

    public Executor getExecutor();
}
