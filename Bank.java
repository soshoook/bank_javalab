import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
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

    public int createAccount(long initBalance){ // создание счета с начальным балансом, возращает id счета
        int id = accountCounter.incrementAndGet();
        accounts.put(id, new Account(id, initBalance));
        return id;
    }

    private void log(String type, int from, int to, long amount, boolean ok, String comment) {
        journal.add(new Transaction(txCounter.incrementAndGet(), LocalDateTime.now(), type,
                from, to, amount, ok, comment, Thread.currentThread().getName()));
        if (ok) successCount.incrementAndGet(); else failCount.incrementAndGet();
    }

    private Account get(int id){
        Account a = accounts.get(id);
        if (a == null) {
            throw new IllegalArgumentException("Нет счёта с id = " + id);
        }
        return a;
    }

    public boolean deposit(int id, long amount){ // пополнение
        if (amount <= 0) {
            log("DEPOSIT", -1, id, amount, false, "сумма должна быть > 0");
            return false;
        }
        Account a = get(id);
        a.getLock().lock();
        try {
            a.setBalanceUnsafe(a.getBalanceUnsafe() + amount);
            log("DEPOSIT", -1, id, amount, true, "");
            return true;} 
        finally {
            a.getLock().unlock();}
    }

    public boolean withdraw(int id, long amount){ // снятие
        if (amount <= 0) {
            log("WITHDRAW", id, -1, amount, false, "сумма должна быть > 0");
            return false;
        }
        Account a = get(id);
        a.getLock().lock();
        try {
            if (a.getBalanceUnsafe() < amount) {
                log("WITHDRAW", id, -1, amount, false, "недостаточно средств");
                return false;
            }
            a.setBalanceUnsafe(a.getBalanceUnsafe() - amount);
            log("WITHDRAW", id, -1, amount, true, "");
            return true;
        } finally {
            a.getLock().unlock();
        }
    }
    
public boolean transfer(int fromId, int toId, long amount) {
        if (amount <= 0) {
            log("TRANSFER", fromId, toId, amount, false, "сумма должна быть > 0");
            return false;
        }
        if (fromId == toId) {
            log("TRANSFER", fromId, toId, amount, false, "перевод на тот же счёт");
            return false;
        }
        Account from = get(fromId);
        Account to = get(toId);

        Account first = fromId < toId ? from : to;
        Account second = fromId < toId ? to : from;

        first.getLock().lock();
        try {
            second.getLock().lock();
            try {
                if (from.getBalanceUnsafe() < amount) {
                    log("TRANSFER", fromId, toId, amount, false, "недостаточно средств");
                    return false;
                }
                from.setBalanceUnsafe(from.getBalanceUnsafe() - amount);
                to.setBalanceUnsafe(to.getBalanceUnsafe() + amount);
                log("TRANSFER", fromId, toId, amount, true, "");
                return true;} 
            finally {
                second.getLock().unlock();}} 
        finally {
            first.getLock().unlock();}
    }

    public long totalBalance() { // общая сумма на всех счетах
        List<Account> list = new ArrayList<>(accounts.values());
        list.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        for (Account a : list) a.getLock().lock();
        try {
            long sum = 0;
            for (Account a : list) sum += a.getBalanceUnsafe();
            return sum;} 
        finally {
            for (Account a : list) a.getLock().unlock();}
    }

    public boolean hasNegBalance(){
        for (Account a : accounts.values()) {
            if (a.getBalance() < 0) return true;
        }
        return false;
    }

    public List<Account> getAccounts(){
        List<Account> list = new ArrayList<>(accounts.values());
        list.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        return list;
    }

    public List<Transaction> getJournal(){
        return new ArrayList<>(journal);
    }

}