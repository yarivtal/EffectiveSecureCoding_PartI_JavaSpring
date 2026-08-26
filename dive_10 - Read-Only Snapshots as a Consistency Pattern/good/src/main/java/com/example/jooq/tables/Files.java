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

public final class Files extends TableImpl<Record> {
    public static final Files FILES = new Files();
    public final Field<UUID> ID = DSL.field(DSL.name("id"), UUID.class);
    public final Field<Long> OWNER_ID = DSL.field(DSL.name("owner_id"), Long.class);
    public final Field<String> STORAGE_KEY = DSL.field(DSL.name("storage_key"), String.class);
    public final Field<Long> STORAGE_VERSION = DSL.field(DSL.name("storage_version"), Long.class);
    public final Field<String> CONTENT_TYPE = DSL.field(DSL.name("content_type"), String.class);
    public final Field<String> ORIGINAL_FILENAME = DSL.field(DSL.name("original_filename"), String.class);

    private Files() {
        super(DSL.name("files"));
    }
}
