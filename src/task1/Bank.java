package task1;

public class Bank {

    public boolean transfer(Account from, Account to, int amount) {
        if (from == to || amount <= 0) {
            return false;
        }

        Account first = from.getId() < to.getId() ? from : to;
        Account second = first == from ? to : from;

        synchronized (first) {
            synchronized (second) {
                if (from.getBalance() < amount) {
                    return false;
                }
                from.withdraw(amount);
                to.deposit(amount);
                return true;
            }
        }
    }

    public long totalMoney(Account[] accounts) {
        long sum = 0;
        for (Account account : accounts) {
            synchronized (account) {
                sum += account.getBalance();
            }
        }
        return sum;
    }
}
