import java.util.concurrent.locks.ReentrantLock;

// класс с банковским счётом
public class Account {
    private final int id; // номер счета
    private long balance; // баланс в копейках
    private final ReentrantLock lock = new ReentrantLock(); // замок, чтобы со счетом работал только один поток в моменте

    public Account(int id, long initBalance){
        if (initBalance < 0){
            throw new IllegalArgumentException("Начальный баланс должен быть положительным");
        }
        this.id = id;
        this.balance = initBalance;
    }

    public int getId() {
        return id;
    }

    public ReentrantLock getLock() { 
        return lock;
    }

    // unsafe - вызывать когда замок уже взят снаружи
    public long getBalanceUnsafe() { // читает баланс без блока 
        return balance;
    }

    public void setBalanceUnsafe(long newBalance) { // записывает баланс без блока
        this.balance = newBalance;
    }

    public long getBalance() { // безопасное чтение
        lock.lock();
        try {
            return balance;} 
        finally {
            lock.unlock();}
    }

}
