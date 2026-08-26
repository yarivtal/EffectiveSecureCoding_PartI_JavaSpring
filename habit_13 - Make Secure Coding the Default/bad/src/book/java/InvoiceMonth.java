public record InvoiceMonth(int value) {
    public InvoiceMonth {
        if (value < 1 || value > 12) {
            throw new IllegalArgumentException("Invalid invoice month.");
        }
    }

    public String folderName() {
        return "%02d".formatted(value);
    }
}
