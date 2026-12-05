package com.hitorro.basetext.termmatch;

import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RankerResultTest {

    private static Document doc(String guid, String hash, String link) {
        Document d = new Document();
        if (guid != null) d.add(new StringField("guid", guid, Field.Store.YES));
        if (hash != null) d.add(new StringField("identityHash", hash, Field.Store.YES));
        if (link != null) d.add(new StringField("moreLink", link, Field.Store.YES));
        return d;
    }

    @Test
    void mapReadsDocumentFields() {
        RankerResult r = new RankerResult(null);
        RankerResultRow row = r.map(1.5f, doc("g-1", "9876543210", "http://x/y"));
        assertEquals("g-1", row.getGuid());
        assertEquals(1.5f, row.getScore());
        assertEquals(9876543210L, row.getHash());
        assertEquals("http://x/y", row.getUrl());
    }

    @Test
    void mapMissingHashDefaultsToZero() {
        RankerResultRow row = new RankerResult(null).map(0.5f, doc("g", null, null));
        assertEquals(0L, row.getHash());
        assertNull(row.getUrl());
    }

    @Test
    void mapEmptyHashDefaultsToZero() {
        assertEquals(0L, new RankerResult(null).map(0.5f, doc("g", "", null)).getHash());
    }

    @Test
    void setErrorFormatsMessage() {
        RankerResult r = new RankerResult(null);
        assertNull(r.getError());
        r.setError("bad term %s", "foo");
        assertTrue(r.getError().contains("foo"), r.getError());
    }

    @Test
    void processAndTermsUsed() {
        RankerResult r = new RankerResult(null);
        RankerResultRow a = new RankerResultRow("a", 1f, 1L, "u1");
        RankerResultRow b = new RankerResultRow("b", 2f, 2L, "u2");
        r.process(List.of(a, b).iterator());
        assertEquals(List.of(a, b), r.getRows());
        r.addTermUsed("x");
        r.addTermsUsed(List.of("y", "z"));
        assertEquals(List.of("x", "y", "z"), r.getTermsUsed());
    }
}
