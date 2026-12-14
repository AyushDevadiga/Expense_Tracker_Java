package model;
public class Expense extends Transaction {

    private String category;
    private String description;

    public Expense(double amount, String expenseDate,
            String category, String description) {

        super(amount, expenseDate);

        this.category = category;
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSummary() {
        return category + " - " + description
                + " - Rs. " + getAmount();
    }

    public String getSummary(boolean includeDate) {

        if (includeDate) {
            return getSummary() + " - " + getExpenseDate();
        }

        return getSummary();
    }
}
