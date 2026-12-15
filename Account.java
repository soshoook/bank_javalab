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
}