public record InvoiceYear(int value) {
    public InvoiceYear {
        if (value < 2000 || value > 2100) {
            throw new IllegalArgumentException("Invalid invoice year.");
        }
    }

    public String folderName() {
        return Integer.toString(value);
    }
}
