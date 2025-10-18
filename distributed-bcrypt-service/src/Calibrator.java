import java.util.concurrent.*;

public class Calibrator {
    public static void main(String[] args) throws Exception {
        String password = (args.length > 0) ? args[0] : "password";
        int logRounds = (args.length > 1) ? Integer.parseInt(args[1]) : 10;
        int iters = (args.length > 2) ? Integer.parseInt(args[2]) : 100;
        int threads = (args.length > 3) ? Integer.parseInt(args[3]) : 4;

        System.out.println("Calibrator: password='" + password + "' logRounds=" + logRounds + " iters=" + iters + " threads=" + threads);

        ExecutorService ex = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);
        long start = System.nanoTime();

        for (int t = 0; t < threads; t++) {
            ex.submit(() -> {
                try {
                    BcryptServiceHandler handler = new BcryptServiceHandler();
                    for (int i = 0; i < iters; i++) {
                        handler.hashPassword(java.util.Collections.singletonList(password), (short)logRounds);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        long end = System.nanoTime();
        long totalHashes = (long) iters * threads;
        double seconds = (end - start) / 1e9;
        double hps = totalHashes / seconds;
        System.out.printf("Total hashes=%d time=%.2fs throughput=%.2f hashes/sec\n", totalHashes, seconds, hps);
        ex.shutdown();
    }
}
