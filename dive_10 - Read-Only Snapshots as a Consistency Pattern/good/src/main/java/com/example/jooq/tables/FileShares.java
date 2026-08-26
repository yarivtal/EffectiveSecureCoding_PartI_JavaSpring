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

public final class FileShares extends TableImpl<Record> {
    public static final FileShares FILE_SHARES = new FileShares();
    public final Field<UUID> FILE_ID = DSL.field(DSL.name("file_id"), UUID.class);
    public final Field<Long> SHARED_WITH_USER_ID = DSL.field(DSL.name("shared_with_user_id"), Long.class);

    private FileShares() {
        super(DSL.name("file_shares"));
    }
}
