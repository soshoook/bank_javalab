import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class Bank {
    private final Map<Integer, Account> accounts = new ConcurrentHashMap<>();
    private final ConcurrentLinkedQueue <Transaction> journal = new ConcurrentLinkedQueue<>();
    private final AtomicLong txCounter = new AtomicLong(); // счетчик
    private final AtomicInteger accountCounter = new AtomicInteger(); // счетчик
    private final AtomicLong successCount = new AtomicLong();
    private final AtomicLong failCount = new AtomicLong();
}