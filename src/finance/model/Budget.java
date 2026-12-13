package finance.model;

public class Budget {

    private String category;
    private double limit;
    private String month;

    public Budget(String category, double limit, String month) {

        if (limit < 0) {
            throw new IllegalArgumentException("Budget cannot be negative.");
        }

        this.category = category;
        this.limit = limit;
        this.month = month;
    }

    public String getCategory() {
        return category;
    }

    public double getLimit() {
        return limit;
    }

    public String getMonth() {
        return month;
    }
}