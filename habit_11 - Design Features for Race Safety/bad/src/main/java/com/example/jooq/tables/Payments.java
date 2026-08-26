/*
 * BOILERPLATE SUPPORT CODE
 *
 * This file is not book content. It exists only so the extracted book snippets
 * can live inside a small, executable project with enough surrounding types to
 * compile demonstrations and tests.
 */
package com.example.jooq.tables;

import java.math.BigDecimal;
import java.util.UUID;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.impl.DSL;
import org.jooq.impl.TableImpl;

public final class Payments extends TableImpl<Record> {
    public static final Payments PAYMENTS = new Payments();
    public final Field<UUID> ID = DSL.field(DSL.name("id"), UUID.class);
    public final Field<Long> OWNER_ID = DSL.field(DSL.name("owner_id"), Long.class);
    public final Field<String> STATUS = DSL.field(DSL.name("status"), String.class);
    public final Field<BigDecimal> AMOUNT = DSL.field(DSL.name("amount"), BigDecimal.class);
    public final Field<String> DESTINATION_ACCOUNT = DSL.field(DSL.name("destination_account"), String.class);

    private Payments() {
        super(DSL.name("payments"));
    }
}
