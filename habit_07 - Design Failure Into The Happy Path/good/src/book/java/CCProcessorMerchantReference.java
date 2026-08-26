public record CCProcessorMerchantReference(String value) {
    public static CCProcessorMerchantReference from(
            CheckoutAttemptId attemptId
    ) {
        return new CCProcessorMerchantReference("checkout-" + attemptId);
    }
}
