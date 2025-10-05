package net.endofcosmos.sword;

import net.endofcosmos.sword.hotspot.HotSpotAgent;
import net.endofcosmos.sword.util.Utils;

import java.lang.invoke.MethodType;

public class Main {

    public static void main(String[] args) throws NoSuchMethodException, IllegalAccessException {
        HotSpotAgent agent = new HotSpotAgent();
        agent.attach((int) ProcessHandle.current().pid());
    }
}
