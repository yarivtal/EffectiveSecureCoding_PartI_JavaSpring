/*
 * BOILERPLATE SUPPORT CODE
 *
 * This file is not book content. It exists only so the extracted book snippets
 * can live inside a small, executable project with enough surrounding types to
 * compile demonstrations and tests.
 */
package com.example.jooq.tables;

import java.util.UUID;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.impl.DSL;
import org.jooq.impl.TableImpl;

public final class PaymentDelegates extends TableImpl<Record> {
    public static final PaymentDelegates PAYMENT_DELEGATES = new PaymentDelegates();
    public final Field<UUID> PAYMENT_ID = DSL.field(DSL.name("payment_id"), UUID.class);
    public final Field<Long> USER_ID = DSL.field(DSL.name("user_id"), Long.class);

    private PaymentDelegates() {
        super(DSL.name("payment_delegates"));
    }
}
