package net.endofcosmos.sword.core;

import com.sun.tools.attach.AgentInitializationException;
import com.sun.tools.attach.AgentLoadException;
import com.sun.tools.attach.VirtualMachine;
import com.sun.tools.attach.spi.AttachProvider;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class MyVirtualMachine extends VirtualMachine {
    /**
     * Initializes a new instance of this class.
     *
     * @param provider The attach provider creating this class.
     * @param id       The abstract identifier that identifies the Java virtual machine.
     * @throws NullPointerException If {@code provider} or {@code id} is {@code null}.
     */
    protected MyVirtualMachine(AttachProvider provider, String id) {
        super(provider, id);
    }

    @Override
    public void detach() throws IOException {
    }

    @Override
    public void loadAgentLibrary(String agentLibrary, String options) throws AgentLoadException, AgentInitializationException, IOException {

    }

    @Override
    public void loadAgentPath(String agentPath, String options) throws AgentLoadException, AgentInitializationException, IOException {

    }

    @Override
    public void loadAgent(String agent, String options) throws AgentLoadException, AgentInitializationException, IOException {

    }

    @Override
    public Properties getSystemProperties() throws IOException {
        return null;
    }

    @Override
    public Properties getAgentProperties() throws IOException {
        return null;
    }

    @Override
    public void startManagementAgent(Properties agentProperties) throws IOException {

    }

    @Override
    public String startLocalManagementAgent() throws IOException {
        return "";
    }

    // --- HotSpot specific methods ---

    // same as SIGQUIT
    public void localDataDump() throws IOException {
        executeCommand("datadump").close();
    }

    // Remote ctrl-break. The output of the ctrl-break actions can
    // be read from the input stream.
    public InputStream remoteDataDump(Object ... args) throws IOException {
        return executeCommand("threaddump", args);
    }

    // Remote heap dump. The output (error message) can be read from the
    // returned input stream.
    public InputStream dumpHeap(Object ... args) throws IOException {
        return executeCommand("dumpheap", args);
    }

    // Heap histogram (heap inspection in HotSpot)
    public InputStream heapHisto(Object ... args) throws IOException {
        return executeCommand("inspectheap", args);
    }

    // set JVM command line flag
    public InputStream setFlag(String name, String value) throws IOException {
        return executeCommand("setflag", name, value);
    }

    // print command line flag
    public InputStream printFlag(String name) throws IOException {
        return executeCommand("printflag", name);
    }

    public InputStream executeJCmd(String command) throws IOException {
        return executeCommand("jcmd", command);
    }

    InputStream execute(String cmd, Object ... args) throws AgentLoadException, IOException {
        return InputStream.nullInputStream();
    }

    public InputStream executeCommand(String cmd, Object ... args) throws IOException {
        return InputStream.nullInputStream();
    }
}
