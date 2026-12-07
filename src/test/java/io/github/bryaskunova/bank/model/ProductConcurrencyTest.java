package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.InsufficientFundsException;
import io.github.bryaskunova.bank.exception.ProductClosedException;
import io.github.bryaskunova.bank.model.enums.Currency;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Проверяют инварианты, которые должны выполняться при любом чередовании потоков:
 * итоговый баланс не зависит от порядка операций.
 */
@Timeout(60)
class ProductConcurrencyTest {

    private static final int THREADS = 8;
    private static final BigDecimal ONE = new BigDecimal("1.00");

    private static void runConcurrently(List<Callable<Void>> tasks)
            throws InterruptedException, ExecutionException, TimeoutException {
        ExecutorService executor = Executors.newFixedThreadPool(tasks.size());
        try {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Void>> futures = new ArrayList<>();
            for (Callable<Void> task : tasks) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return task.call();
                }));
            }
            start.countDown();
            for (Future<Void> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("Параллельные пополнения не теряются")
    void shouldNotLoseTopUpsWhenToppedUpConcurrently() throws Exception {
        DebitCard card = new DebitCard("Дебетовая", Currency.RUB, BigDecimal.ZERO);
        int perThread = 500;
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            tasks.add(() -> {
                for (int j = 0; j < perThread; j++) {
                    card.topUp(ONE);
                }
                return null;
            });
        }

        runConcurrently(tasks);

        assertEquals(new BigDecimal("4000.00"), card.getBalance());
    }

    @Test
    @DisplayName("Параллельные списания не уводят дебетовую карту в минус")
    void shouldNotOverdrawDebitCardWhenWithdrawnConcurrently() throws Exception {
        DebitCard card = new DebitCard("Дебетовая", Currency.RUB, new BigDecimal("1000"));
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        int attemptsPerThread = 250;
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            tasks.add(() -> {
                for (int j = 0; j < attemptsPerThread; j++) {
                    try {
                        card.withdraw(ONE);
                        succeeded.incrementAndGet();
                    } catch (InsufficientFundsException e) {
                        rejected.incrementAndGet();
                    }
                }
                return null;
            });
        }

        runConcurrently(tasks);

        assertEquals(1000, succeeded.get());
        assertEquals(THREADS * attemptsPerThread - 1000, rejected.get());
        assertEquals(new BigDecimal("0.00"), card.getBalance());
    }

    @Test
    @DisplayName("Пополнения во время закрытия вклада не теряются: сумма выплаты равна принятым пополнениям")
    void shouldPayOutEveryAcceptedTopUpWhenDepositIsClosedConcurrently() throws Exception {
        Deposit deposit = new Deposit("Вклад", Currency.RUB, BigDecimal.ZERO);
        AtomicInteger accepted = new AtomicInteger();
        BigDecimal[] payout = new BigDecimal[1];
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            tasks.add(() -> {
                for (int j = 0; j < 100_000; j++) {
                    try {
                        deposit.topUp(ONE);
                        accepted.incrementAndGet();
                    } catch (ProductClosedException e) {
                        return null;
                    }
                }
                return null;
            });
        }
        tasks.add(() -> {
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
            while (accepted.get() < 100 && System.nanoTime() < deadline) {
                Thread.onSpinWait();
            }
            payout[0] = deposit.close();
            return null;
        });

        runConcurrently(tasks);

        assertTrue(deposit.isClosed());
        assertEquals(new BigDecimal("0.00"), deposit.getBalance());
        assertEquals(ONE.multiply(BigDecimal.valueOf(accepted.get())), payout[0]);
    }
}
