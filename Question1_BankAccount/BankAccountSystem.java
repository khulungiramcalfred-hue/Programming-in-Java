import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;

class BankAccount {
    private double balance;
    public static final double WITHDRAWAL_LIMIT = 500000.0;

    public BankAccount(double openingBalance) {
        this.balance = openingBalance;
    }

    public synchronized void deposit(double amount) {
        balance += amount;
        System.out.printf("Depositor deposited MWK %.2f. Balance: MWK %.2f%n",
                amount, balance);
        notifyAll();
    }

    public synchronized void withdraw(double amount)
            throws InsufficientFundsException, InterruptedException {
        if (amount > WITHDRAWAL_LIMIT) {
            throw new InsufficientFundsException(
                    "Withdrawal rejected: amount is above the MWK 500,000 limit.");
        }

        while (amount > balance) {
            System.out.printf("Withdrawer is waiting: MWK %.2f is unavailable. Balance: MWK %.2f%n",
                    amount, balance);
            wait();
        }

        balance -= amount;
        System.out.printf("Withdrawer withdrew MWK %.2f. Balance: MWK %.2f%n",
                amount, balance);
    }

    public synchronized double getBalance() {
        return balance;
    }
}

class Depositor extends Thread {
    private final BankAccount account;

    public Depositor(BankAccount account) {
        this.account = account;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= 5; i++) {
                account.deposit(10000.0);
                Thread.sleep(300);
            }
        } catch (InterruptedException exception) {
            interrupt();
            System.out.println("Depositor thread was interrupted.");
        }
    }
}

class Withdrawer implements Runnable {
    private final BankAccount account;

    public Withdrawer(BankAccount account) {
        this.account = account;
    }

    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            try {
                account.withdraw(15000.0);
                Thread.sleep(300);
            } catch (InsufficientFundsException exception) {
                System.out.println(exception.getMessage());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                System.out.println("Withdrawer thread was interrupted.");
                break;
            }
        }
    }
}

public class BankAccountSystem {
    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);
        BankAccount account = null;

        try {
            System.out.print("Enter account holder name: ");
            String accountHolder = keyboard.nextLine();
            System.out.print("Enter opening balance (MWK): ");
            double openingBalance = keyboard.nextDouble();

            if (openingBalance < 0) {
                throw new IllegalArgumentException(
                        "The opening balance cannot be negative.");
            }

            account = new BankAccount(openingBalance);
            System.out.printf("Account opened for %s with MWK %.2f%n",
                    accountHolder, openingBalance);
        } catch (InputMismatchException exception) {
            System.out.println("Invalid input: please enter a numeric opening balance.");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        } catch (NoSuchElementException exception) {
            System.out.println("Invalid input: account name and opening balance are required.");
        } finally {
            keyboard.close();
            System.out.println("Keyboard input processing finished.");
        }

        if (account == null) {
            return;
        }

        Depositor depositor = new Depositor(account);
        Thread withdrawer = new Thread(new Withdrawer(account), "Withdrawer");
        depositor.setPriority(Thread.MIN_PRIORITY);
        withdrawer.setPriority(Thread.MAX_PRIORITY);

        depositor.start();
        withdrawer.start();

        try {
            depositor.join();
            withdrawer.join();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread was interrupted.");
        }

        System.out.printf("Final balance: MWK %.2f%n", account.getBalance());
    }
}
