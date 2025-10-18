import java.net.InetAddress;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import org.apache.log4j.BasicConfigurator;
import org.apache.log4j.Logger;

import org.apache.thrift.TProcessor;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TMultiplexedProtocol;
import org.apache.thrift.server.TThreadPoolServer;
import org.apache.thrift.transport.TFramedTransport;
import org.apache.thrift.transport.TServerSocket;
import org.apache.thrift.transport.TSocket;
import org.apache.thrift.transport.TTransport;
import org.apache.thrift.protocol.TProtocol;

public class FENode {
    static Logger log;

    // Registry of BEs
    static List<BENodeInfo> beRegistry = new ArrayList<>();
    static ReentrantReadWriteLock registryLock = new ReentrantReadWriteLock();

    // Executor for parallel dispatch
    static ExecutorService executor = Executors.newFixedThreadPool(32);

    public static void main(String [] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: java FENode port");
            System.exit(-1);
        }

        BasicConfigurator.configure();
        log = Logger.getLogger(FENode.class.getName());

        int port = Integer.parseInt(args[0]);
        log.info("Starting FE node on port " + port + " as " + getHostName());

        // Register both processors with a multiplexed processor
        org.apache.thrift.TMultiplexedProcessor mp = new org.apache.thrift.TMultiplexedProcessor();
        mp.registerProcessor("BcryptService", new BcryptService.Processor<BcryptService.Iface>(new FEBcryptServiceHandler()));
        mp.registerProcessor("RegistrationService", new RegistrationService.Processor<RegistrationService.Iface>(new RegistrationServiceHandler()));

        TServerSocket socket = new TServerSocket(port);
        TThreadPoolServer.Args sargs = new TThreadPoolServer.Args(socket);
        sargs.protocolFactory(new TBinaryProtocol.Factory());
        sargs.transportFactory(new TFramedTransport.Factory());
        sargs.processor(mp);
        sargs.maxWorkerThreads(128);

        TThreadPoolServer server = new TThreadPoolServer(sargs);
        server.serve();
    }

    static String getHostName() {
        try { return InetAddress.getLocalHost().getHostName(); }
        catch (Exception e) { return "localhost"; }
    }

    // Handler that implements RegistrationService so BEs can register/unregister
    public static class RegistrationServiceHandler implements RegistrationService.Iface {
        @Override
        public void registerBE(String host, int port) {
            registryLock.writeLock().lock();
            try {
                beRegistry.add(new BENodeInfo(host, port));
                log.info("Registered BE: " + host + ":" + port);
            } finally {
                registryLock.writeLock().unlock();
            }
        }

        @Override
        public void unregisterBE(String host, int port) {
            registryLock.writeLock().lock();
            try {
                beRegistry.removeIf(b -> b.host.equals(host) && b.port == port);
                log.info("Unregistered BE: " + host + ":" + port);
            } finally {
                registryLock.writeLock().unlock();
            }
        }
    }

    // Handler for BcryptService that dispatches to BEs
    public static class FEBcryptServiceHandler implements BcryptService.Iface {
        @Override
        public java.util.List<java.lang.String> hashPassword(java.util.List<java.lang.String> password, short logRounds) throws IllegalArgument {
            if (password == null || password.isEmpty() || password.get(0) == null || password.get(0).length() == 0) {
                throw new IllegalArgument("Password cannot be empty");
            }
            String pw = password.get(0);
            registryLock.readLock().lock();
            List<BENodeInfo> snapshot;
            try {
                snapshot = new ArrayList<>(beRegistry);
            } finally {
                registryLock.readLock().unlock();
            }

            if (snapshot.isEmpty()) {
                // No BEs; fallback to local
                return new BcryptServiceHandler().hashPassword(java.util.Collections.singletonList(pw), logRounds);
            }

            // Pick one BE at random for this simple single request
            BENodeInfo be = snapshot.get(new Random().nextInt(snapshot.size()));
            try {
                // open connection and call BE
                TSocket sock = new TSocket(be.host, be.port);
                TTransport transport = new TFramedTransport(sock);
                TProtocol protocol = new TBinaryProtocol(transport);
                TMultiplexedProtocol mp = new TMultiplexedProtocol(protocol, "BcryptService");
                BcryptService.Client client = new BcryptService.Client(mp);
                transport.open();
                java.util.List<java.lang.String> result = client.hashPassword(java.util.Collections.singletonList(pw), logRounds);
                transport.close();
                return result;
            } catch (Exception e) {
                // On failure, remove BE and fallback locally
                registryLock.writeLock().lock();
                try {
                    beRegistry.removeIf(b -> b.host.equals(be.host) && b.port == be.port);
                } finally {
                    registryLock.writeLock().unlock();
                }
                return new BcryptServiceHandler().hashPassword(java.util.Collections.singletonList(pw), logRounds);
            }
        }

        @Override
        public java.util.List<java.lang.Boolean> checkPassword(java.util.List<java.lang.String> password, java.util.List<java.lang.String> hashed) throws IllegalArgument {
            // For demo purposes, run locally
            return new BcryptServiceHandler().checkPassword(password, hashed);
        }
    }

    // Simple struct for BE info
    static class BENodeInfo {
        String host;
        int port;
        BENodeInfo(String h, int p) { host = h; port = p; }
    }
}
