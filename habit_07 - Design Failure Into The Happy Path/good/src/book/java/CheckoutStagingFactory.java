import org.springframework.stereotype.Component;

@Component
class CheckoutStagingFactory {
    private final OrdersRepository m_orders;
    private final PendingPaymentOrdersRepository m_pendingPaymentOrders;
    private final InventoryRepository m_inventory;
    private final StagedInventoryRepository m_stagedInventory;

    CheckoutStagingFactory(
            OrdersRepository orders,
            PendingPaymentOrdersRepository pendingPaymentOrders,
            InventoryRepository inventory,
            StagedInventoryRepository stagedInventory
    ) {
        m_orders = orders;
        m_pendingPaymentOrders = pendingPaymentOrders;
        m_inventory = inventory;
        m_stagedInventory = stagedInventory;
    }

    CheckoutStaging create(
            CheckoutAttemptTransaction owner,
            DatabaseTransaction transaction
    ) {
        return new CheckoutStaging(
            owner,
            transaction,
            m_orders,
            m_pendingPaymentOrders,
            m_inventory,
            m_stagedInventory
        );
    }
}
