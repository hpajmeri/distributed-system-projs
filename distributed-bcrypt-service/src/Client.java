public class Client {
    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: java Client FE_host FE_port password");
            System.exit(-1);
        }
        String feHost = args[0];
        int fePort = Integer.parseInt(args[1]);
        String password = args[2];

        // Connect to FE directly and call hashPassword
        org.apache.thrift.transport.TSocket socket = new org.apache.thrift.transport.TSocket(feHost, fePort);
        org.apache.thrift.transport.TTransport transport = new org.apache.thrift.transport.TFramedTransport(socket);
        org.apache.thrift.protocol.TProtocol proto = new org.apache.thrift.protocol.TBinaryProtocol(transport);
        org.apache.thrift.protocol.TMultiplexedProtocol mp = new org.apache.thrift.protocol.TMultiplexedProtocol(proto, "BcryptService");
        BcryptService.Client client = new BcryptService.Client(mp);
        transport.open();
        java.util.List<java.lang.String> pw = new java.util.ArrayList<>();
        pw.add(password);
        java.util.List<java.lang.String> hashedList = client.hashPassword(pw, (short)10);
        String hashed = (hashedList != null && !hashedList.isEmpty()) ? hashedList.get(0) : null;
        System.out.println("Hashed: " + hashed);
        java.util.List<java.lang.String> hashArg = new java.util.ArrayList<>();
        hashArg.add(hashed);
        java.util.List<java.lang.Boolean> okList = client.checkPassword(pw, hashArg);
        boolean ok = (okList != null && !okList.isEmpty()) ? okList.get(0) : false;
        System.out.println("Check: " + ok);
        transport.close();
    }
}
