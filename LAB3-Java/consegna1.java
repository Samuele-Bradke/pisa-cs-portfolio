import java.util.*;

class consegna1 {
    public static class amount_of_primes implements Runnable {
        private int upper_limit;
        public amount_of_primes(int upper_limit){
            this.upper_limit=upper_limit;
        }
        public void run() {
            long startTime = System.nanoTime();
            int count = 0;
            for (int i=1; i<=upper_limit; i++){
                if (prime(i)) count++;
            }
            long endTime = System.nanoTime();
            System.out.printf("%s: Number of primes <= %d is %d. They where found in %d nanoseconds\n",Thread.currentThread().getName(),upper_limit,count,(endTime - startTime));
        }
    }

    public static boolean prime(int n){
        for(int i=2; i<=n/2; i++){
            if(n%i==0) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        int n = 10000000;
        //Comment from here
        
        Scanner input = new Scanner(System.in);
        System.out.print("amount of Threads: ");
        int threads = input.nextInt();
        input.close();
        List<Thread> threadList = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(new amount_of_primes(n));
            threadList.add(t);
            t.start();
        }
        for (Thread t : threadList) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        //to here
        //or here
        /*
        for (int j=1; j<=32; j+=2){
            int threads = j;
            System.out.println("amount of Threads: " + threads);
            List<Thread> threadList = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                Thread t = new Thread(new amount_of_primes(n));
                threadList.add(t);
                t.start();
            }
            for (Thread t : threadList) {
                try {
                    t.join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        */
        //to here
        System.out.println("Done");
    }
}

