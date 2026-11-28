package task1;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    private static final int ACCOUNTS_COUNT = 100;
    private static final int THREADS_COUNT = 5000;
    private static final int MAX_INITIAL_BALANCE = 10_000;
    private static final int MAX_TRANSFER = 2_000;

    public static void main(String[] args) throws InterruptedException {
        Bank bank = new Bank();
        Random random = new Random();

        Account[] accounts = new Account[ACCOUNTS_COUNT];
        for (int i = 0; i < ACCOUNTS_COUNT; i++) {
            accounts[i] = new Account(i, random.nextInt(MAX_INITIAL_BALANCE + 1));
        }

        long totalBefore = bank.totalMoney(accounts);
        System.out.println("Сума грошей у банку до переказів: " + totalBefore);

        AtomicInteger success = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < THREADS_COUNT; i++) {
            Thread thread = new Thread(() -> {
                Random r = new Random();
                Account from = accounts[r.nextInt(ACCOUNTS_COUNT)];
                Account to = accounts[r.nextInt(ACCOUNTS_COUNT)];
                int amount = r.nextInt(MAX_TRANSFER) + 1;
                if (bank.transfer(from, to, amount)) {
                    success.incrementAndGet();
                } else {
                    rejected.incrementAndGet();
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        long totalAfter = bank.totalMoney(accounts);
        System.out.println("Сума грошей у банку після переказів: " + totalAfter);
        System.out.println("Успішних переказів: " + success.get() + ", відхилених: " + rejected.get());
        System.out.println(totalBefore == totalAfter
                ? "Суми збігаються - переказ працює коректно."
                : "ПОМИЛКА: суми не збігаються!");
    }
}
