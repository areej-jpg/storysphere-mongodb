package com.storysphere.infrastructure.persistence.mongo;

import com.mongodb.MongoException;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Runs work in a MongoDB transaction and retries it when the server reports a transient
 * conflict (for example two requests touching the same review at once).
 *
 * <p>The work may run more than once, so it must only touch MongoDB. Allocate sequence ids
 * before calling {@link #execute}; doing it inside would make every writer conflict on the counter.
 */
@Component
public class MongoTransactionRunner {

    private static final long RETRY_WINDOW_NANOS = TimeUnit.SECONDS.toNanos(10);

    private final TransactionTemplate template;

    public MongoTransactionRunner(MongoTransactionManager transactionManager) {
        this.template = new TransactionTemplate(transactionManager);
    }

    public <T> T execute(Supplier<T> work) {
        long deadline = System.nanoTime() + RETRY_WINDOW_NANOS;
        for (int attempt = 0; ; attempt++) {
            try {
                return template.execute(status -> work.get());
            } catch (RuntimeException ex) {
                if (!isTransient(ex) || System.nanoTime() > deadline) {
                    throw ex;
                }
                backOff(attempt, ex);
            }
        }
    }

    public void run(Runnable work) {
        execute(() -> {
            work.run();
            return null;
        });
    }

    private static boolean isTransient(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof MongoException mongo
                    && mongo.hasErrorLabel(MongoException.TRANSIENT_TRANSACTION_ERROR_LABEL)) {
                return true;
            }
        }
        return false;
    }

    private static void backOff(int attempt, RuntimeException original) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(1, (2L << Math.min(attempt, 5)) + 1));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw original;
        }
    }
}
