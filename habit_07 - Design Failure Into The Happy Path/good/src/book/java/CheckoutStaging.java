import java.time.Instant;

public final class CheckoutStaging {
    private final CheckoutAttemptTransaction m_owner;
    private final DatabaseTransaction m_transaction;
    private final OrdersRepository m_orders;
    private final PendingPaymentOrdersRepository m_pendingPaymentOrders;
    private final InventoryRepository m_inventory;
    private final StagedInventoryRepository m_stagedInventory;

    CheckoutStaging(
            CheckoutAttemptTransaction owner,
            DatabaseTransaction transaction,
            OrdersRepository orders,
            PendingPaymentOrdersRepository pendingPaymentOrders,
            InventoryRepository inventory,
            StagedInventoryRepository stagedInventory
    ) {
        m_owner = owner;
        m_transaction = transaction;
        m_orders = orders;
        m_pendingPaymentOrders = pendingPaymentOrders;
        m_inventory = inventory;
        m_stagedInventory = stagedInventory;
    }

    public void createPaymentPendingOrder() {
        OrderRecord thisOrder = m_orders.removeForCheckout(
            m_transaction,
            m_owner.orderId()
        );

        m_pendingPaymentOrders.stage(
            m_transaction,
            m_owner.id().get(),
            m_owner.orderId(),
            thisOrder
        );
    }

    public void reserveInventoryUntilExpiration() {
        MovedItemRecord thisItem = m_inventory.removeForCheckout(
            m_transaction,
            m_owner.itemId()
        );

        m_stagedInventory.stage(
            m_transaction,
            m_owner.id().get(),
            m_owner.itemId(),
            thisItem,
            m_owner.expiresAt()
        );
    }

    public void recordAuditEvent(AuditLog auditLog) {
        // Record the checkout attempt without treating it as completed.
        auditLog.recordCheckoutStarted(
            m_transaction,
            m_owner.actorId(),
            m_owner.id().get(),
            m_owner.itemId()
        );
    }

    public void rollbackDueToPaymentRejected() {
        markPaymentRejected();
        releaseHold();
        m_owner.finalizeFailed("payment rejected");
    }

    public void rollbackDueToExpiration() {
        markExpired();
        releaseHold();
        m_owner.finalizeExpired(m_owner.expiresAt());
    }

    public void commitToSale(CCProcessorReference pspReference) {
        markPaid(pspReference);
        convertHoldToSale();
        m_owner.finalizePaid(pspReference);
    }

    private void releaseHold() {
        MovedItemRecord item = m_stagedInventory.remove(m_transaction, m_owner.id().get());
        m_inventory.restore(m_transaction, item);
    }

    private void markPaymentRejected() {
        OrderRecord order = m_pendingPaymentOrders.remove(m_transaction, m_owner.id().get());
        m_orders.restoreRejected(m_transaction, order);
    }

    private void convertHoldToSale() {
        m_stagedInventory.consume(m_transaction, m_owner.id().get());
    }

    private void markPaid(CCProcessorReference pspReference) {
        OrderRecord order = m_pendingPaymentOrders.remove(m_transaction, m_owner.id().get());
        m_orders.restorePaid(m_transaction, order, pspReference);
    }

    private void markExpired() {
        OrderRecord order = m_pendingPaymentOrders.remove(m_transaction, m_owner.id().get());
        m_orders.restoreExpired(m_transaction, order);
    }
}
