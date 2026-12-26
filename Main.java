package bank;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final Map<String, Account> accounts = new LinkedHashMap<>();
    private static int nextNumber = 1001;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n1.Open account  2.Deposit  3.Withdraw  4.Transfer  5.Statement  6.Add interest  0.Exit");
            String choice = ask("Choice");
            try {
                switch (choice) {
                    case "1" -> open();
                    case "2" -> {
                        Account a = find("Account number");
                        a.deposit(amount());
                        System.out.println("Balance: " + a.getBalance());
                    }
                    case "3" -> {
                        Account a = find("Account number");
                        a.withdraw(amount());
                        System.out.println("Balance: " + a.getBalance());
                    }
                    case "4" -> {
                        Account from = find("From account");
                        Account to = find("To account");
                        from.transferTo(to, amount());
                        System.out.println("Transfer done");
                    }
                    case "5" -> statement(find("Account number"));
                    case "6" -> {
                        if (find("Account number") instanceof SavingsAccount s) {
                            s.applyInterest();
                            System.out.println("Balance: " + s.getBalance());
                        } else {
                            System.out.println("Only savings accounts earn interest");
                        }
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice");
                }
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number");
            } catch (IllegalArgumentException | InsufficientFundsException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void open() {
        String type = ask("Type (S = Savings, C = Current)").toUpperCase();
        if (!type.equals("S") && !type.equals("C")) {
            throw new IllegalArgumentException("Type S or C");
        }
        String name = ask("Holder name");
        String number = String.valueOf(nextNumber);
        BigDecimal first = amount();
        Account a = type.equals("S") ? new SavingsAccount(number, name, first)
                                     : new CurrentAccount(number, name, first);
        accounts.put(number, a);
        nextNumber++;
        System.out.println("Account opened. Number: " + number);
    }

    private static void statement(Account a) {
        System.out.println("\nAccount " + a.getAccountNumber() + " - " + a.getHolderName());
        System.out.printf("%-16s  %-12s  %12s  %12s%n", "Date", "Type", "Amount", "Balance");
        a.getHistory().forEach(System.out::println);
    }

    private static Account find(String prompt) {
        Account a = accounts.get(ask(prompt));
        if (a == null) throw new IllegalArgumentException("Account not found");
        return a;
    }

    private static BigDecimal amount() {
        return new BigDecimal(ask("Amount"));
    }

    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        if (!in.hasNextLine()) System.exit(0);
        return in.nextLine().trim();
    }
}
