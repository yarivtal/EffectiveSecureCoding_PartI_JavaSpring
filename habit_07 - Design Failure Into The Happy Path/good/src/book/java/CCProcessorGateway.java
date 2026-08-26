import java.util.concurrent.TimeoutException;

public interface CCProcessorGateway {
    CCProcessorSession createSession(
            CCProcessorMerchantReference merchantReference,
            Money amount,
            ReturnUrl returnUrl,
            CCProcessorIdempotencyKey idempotencyKey
    ) throws TimeoutException;

    void verifyWebhook(CCProcessorNotification event);
}
