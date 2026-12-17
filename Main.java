import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class Main {
    static Bank bank = new Bank();
    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        while (true) {
            System.out.println();
            System.out.println("1. Создать счёт");
            System.out.println("2. Пополнить счёт");
            System.out.println("3. Снять со счёта");
            System.out.println("4. Перевести между счетами");
            System.out.println("5. Показать счета");
            System.out.println("6. Показать журнал");
            System.out.println("7. Случайные переводы (симуляция)");
            System.out.println("0. Выход");
            int choice = readInt("Выберите пункт");

            if (choice == 0) {
                break;
            }
            try {
                if (choice == 1) {
                    int id = bank.createAccount(readInt("Начальный баланс (руб.)") * 100L);
                    System.out.println("Создан счёт №" + id);
                } else if (choice == 2) {
                    int id = readInt("Номер счёта");
                    print(bank.deposit(id, readInt("Сумма (руб.)") * 100L));
                } else if (choice == 3) {
                    int id = readInt("Номер счёта");
                    print(bank.withdraw(id, readInt("Сумма (руб.)") * 100L));
                } else if (choice == 4) {
                    int from = readInt("Со счёта №");
                    int to = readInt("На счёт №");
                    print(bank.transfer(from, to, readInt("Сумма (руб.)") * 100L));
                } else if (choice == 5) {
                    showAccounts();
                } else if (choice == 6) {
                    showJournal();
                } else if (choice == 7) {
                    simulation();
                } else {
                    System.out.println("Нет такого пункта.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }

        writeJournal();
        System.out.println("Журнал записан в journal.txt");
    }

    static void print(boolean ok) {
        System.out.println(ok ? "Готово" : "Отказ (причина записана в журнале)");
    }

    static void showAccounts() {
        for (Account a : bank.getAccounts()) {
            System.out.println("Счёт №" + a.getId() + ": " + format(a.getBalance()));
        }
        System.out.println("Всего денег в банке: " + format(bank.totalBalance()));
    }

    static void showJournal() {
        List<Transaction> list = sortedJournal();
        for (int i = Math.max(0, list.size() - 20); i < list.size(); i++) {
            System.out.println(list.get(i));
        }
        System.out.println("(последние 20, всего записей: " + list.size() + ")");
    }

    static void simulation() throws InterruptedException {
        int count = bank.getAccounts().size();
        if (count < 2) {
            System.out.println("Сначала создайте минимум 2 счёта (пункт 1).");
            return;
        }
        int threads = readInt("Количество потоков", 8);
        int transfers = readInt("Количество переводов", 10000);
        long maxAmount = readInt("Максимальная сумма перевода (руб.)", 500) * 100L;

        long totalBefore = bank.totalBalance();
        System.out.println("Сумма до переводов:    " + format(totalBefore));

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        for (int i = 0; i < transfers; i++) {
            pool.submit(() -> {
                ThreadLocalRandom r = ThreadLocalRandom.current();
                int from = r.nextInt(1, count + 1);   
                int to = r.nextInt(1, count + 1);
                bank.transfer(from, to, r.nextLong(1, maxAmount + 1));
            });
        }
        pool.shutdown();
        if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
            System.out.println("возможен дедлок, не уложились в минуту");
            pool.shutdownNow();
            return;
        }

        long totalAfter = bank.totalBalance();
        System.out.println("Сумма после переводов: " + format(totalAfter));
        System.out.println("Сумма сохранилась:     " + (totalBefore == totalAfter));
        System.out.println("Отрицательные балансы: " + bank.hasNegBalance());
        System.out.println("Успешных операций:     " + bank.successCount.get());
        System.out.println("Неуспешных операций:   " + bank.failCount.get());
        showAccounts();
    }

    static int readInt(String text) {
        while (true) {
            System.out.print(text + ": ");
            try {
                return Integer.parseInt(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Нужно целое число.");
            }
        }
    }

    static int readInt(String text, int defaultValue) {
        while (true) {
            System.out.print(text + " [по умолчанию: " + defaultValue + "]: ");
            String line = in.nextLine().trim();
            if (line.isEmpty()) {
                return defaultValue;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Нужно целое число.");
            }
        }
    }

    static List<Transaction> sortedJournal() {
        List<Transaction> list = bank.getJournal();
        list.sort(Comparator.comparingLong(Transaction::id));
        return list;
    }

    static void writeJournal() throws Exception {
        List<String> lines = new ArrayList<>();
        for (Transaction t : sortedJournal()) {
            lines.add(t.toString());
        }
        Files.write(Path.of("journal.txt"), lines);
    }

    static String format(long kopecks) {
        return String.format("%d.%02d", kopecks / 100, kopecks % 100);
    }
}