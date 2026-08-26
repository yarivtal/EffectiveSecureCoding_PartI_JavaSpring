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

public final class Invoices extends TableImpl<Record> {
    public static final Invoices INVOICES = new Invoices();
    public final Field<UUID> ID = DSL.field(DSL.name("id"), UUID.class);
    public final Field<UUID> FILE_ID = DSL.field(DSL.name("file_id"), UUID.class);
    public final Field<String> OWNER_USER_ID = DSL.field(DSL.name("owner_user_id"), String.class);
    public final Field<String> CLIENT_USER_ID = DSL.field(DSL.name("client_user_id"), String.class);
    public final Field<String> TENANT_ID = DSL.field(DSL.name("tenant_id"), String.class);
    public final Field<String> USER_ID = DSL.field(DSL.name("user_id"), String.class);
    public final Field<String> STATUS = DSL.field(DSL.name("status"), String.class);
    public final Field<UUID> INVOICE_ID = DSL.field(DSL.name("invoice_id"), UUID.class);
    public final Field<String> DELEGATE_USER_ID = DSL.field(DSL.name("delegate_user_id"), String.class);
    public final Field<Integer> STORAGE_YEAR = DSL.field(DSL.name("storage_year"), Integer.class);
    public final Field<Integer> STORAGE_MONTH = DSL.field(DSL.name("storage_month"), Integer.class);
    public final Field<UUID> STORAGE_NAME_PART_A = DSL.field(DSL.name("storage_name_part_a"), UUID.class);
    public final Field<UUID> STORAGE_NAME_PART_B = DSL.field(DSL.name("storage_name_part_b"), UUID.class);

    private Invoices() {
        super(DSL.name("invoices"));
    }
}
