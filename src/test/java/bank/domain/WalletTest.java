package bank.domain;

import bank.domain.exception.DomainException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WalletTest {

    private final Wallet wallet = new Wallet(UUID.randomUUID());

    @Test
    void balanceIncludesCategorizedAndUncategorizedTransactions() {
        long groceries = wallet.addCategory(TransactionType.EXPENSE, "Groceries");
        wallet.addTransaction(Wallet.UNCATEGORIZED_ID,
                Transaction.create(TransactionType.INCOME, new BigDecimal("100.0"), null));
        wallet.addTransaction(groceries,
                Transaction.create(TransactionType.EXPENSE, new BigDecimal("35.5"), null));

        assertEquals(new BigDecimal("64.5"), wallet.balance());
    }

    @Test
    void budgetIsExceededOnlyAfterSpendingMoreThanTheLimit() {
        long food = wallet.addCategory(TransactionType.EXPENSE, "Food");
        wallet.setBudget(food, new BigDecimal("20.0"));
        wallet.addTransaction(food,
                Transaction.create(TransactionType.EXPENSE, new BigDecimal("20.0"), null));

        BudgetStatus atLimit = wallet.budgetStatus(food);
        assertEquals(new BigDecimal("0.0"), atLimit.remaining());
        assertFalse(atLimit.exceeded());

        wallet.addTransaction(food,
                Transaction.create(TransactionType.EXPENSE, new BigDecimal("0.1"), null));

        BudgetStatus overLimit = wallet.budgetStatus(food);
        assertEquals(new BigDecimal("-0.1"), overLimit.remaining());
        assertTrue(overLimit.exceeded());
    }

    @Test
    void rejectedIncomeLeavesExpenseCategoryEmpty() {
        long food = wallet.addCategory(TransactionType.EXPENSE, "Food");
        Transaction income = Transaction.create(TransactionType.INCOME, BigDecimal.TEN, null);

        assertThrows(DomainException.class, () -> wallet.addTransaction(food, income));
        assertTrue(wallet.transactions(food).isEmpty());
    }

    @Test
    void removingExpenseCategoryKeepsItsTransactionsAndClearsItsBudget() {
        long food = wallet.addCategory(TransactionType.EXPENSE, "Food");
        wallet.setBudget(food, new BigDecimal("50.0"));
        Transaction expense = Transaction.create(TransactionType.EXPENSE, new BigDecimal("12.5"), null);
        wallet.addTransaction(food, expense);

        wallet.removeCategory(TransactionType.EXPENSE, food);

        assertTrue(wallet.findCategoryId("Food").isEmpty());
        assertEquals(List.of(expense), wallet.transactions(Wallet.UNCATEGORIZED_ID));
        assertEquals(new BigDecimal("-12.5"), wallet.balance());
        assertFalse(wallet.budgets().containsKey(food));
    }
}
