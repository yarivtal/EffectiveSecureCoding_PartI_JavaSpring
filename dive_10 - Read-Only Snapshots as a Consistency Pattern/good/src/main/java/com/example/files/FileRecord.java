/*
 * BOILERPLATE SUPPORT CODE
 *
 * This file is not book content. It exists only so the extracted book snippets
 * can live inside a small, executable project with enough surrounding types to
 * compile demonstrations and tests.
 */
package com.example.files;

public record FileRecord(
        String storageKey,
        long storageVersion,
        String contentType,
        String originalFilename
) { }
