import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    static int readInt(Scanner in, String prompt, int defaultValue, int min, int max){ // читает целое число из консоли

    }

    static void writeJournal(Bank bank, Path path) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Transaction t : bank.getJournal()) lines.add(t.toString());
        Files.write(path, lines);
    }

    static String format(long kopecks){
        return String.format("%d.%02d", kopecks / 100, kopecks % 100);
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("=== Система банка ===");
        System.out.println("Параметры вводятся пользователем с клавиатуры. Пустая строка = значение по умолчанию.\n");

        int accountsCount = readInt(in, "Количество счетов: ", 10, 2, 10_000);
        long initialRub = readInt(in, "Начальный баланс каждого счёта (руб.): ", 1000, 0, 1_000_000_000);
        long initialBalance = initialRub * 100;
        int threads = readInt(in, "Количество потоков: ", 8, 1, 256);
        int transfers = readInt(in, "Количество случайных переводов: ", 10_000, 1, 10_000_000);
        long maxAmountRub = readInt(in, "Максимальная сумма одного перевода (руб.): ", 500, 1, 1_000_000_000);
        long maxAmount = maxAmountRub * 100;

        Bank bank = new Bank();
        for (int i = 0; i < accountsCount; i++) {
            bank.createAccount(initialBalance);
        }

        long totalBefore = bank.totalBalance();
        System.out.println("\nСумма до переводов: " + format(totalBefore));

    }
}