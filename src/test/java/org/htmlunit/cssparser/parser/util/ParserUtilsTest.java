/*
 * Copyright (c) 2019-2026 Ronald Brill.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.htmlunit.cssparser.parser.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.htmlunit.cssparser.util.ParserUtils;
import org.junit.jupiter.api.Test;

/**
 * @author Ronald Brill
 */
public class ParserUtilsTest {

    /**
     * @throws Exception on failure
     */
    @Test
    public void trimBy() {
        assertEquals("test", ParserUtils.trimBy(new StringBuilder("test"), 0, 0));

        assertEquals("est", ParserUtils.trimBy(new StringBuilder("test"), 1, 0));
        assertEquals("st", ParserUtils.trimBy(new StringBuilder("test"), 2, 0));

        assertEquals("tes", ParserUtils.trimBy(new StringBuilder("test"), 0, 1));
        assertEquals("te", ParserUtils.trimBy(new StringBuilder("test"), 0, 2));

        assertEquals("e", ParserUtils.trimBy(new StringBuilder("test"), 1, 2));
    }

    /**
     * @throws Exception on failure
     */
    @Test
    public void trimUrl() {
        assertEquals("test", ParserUtils.trimUrl(new StringBuilder("url(test)")));
        assertEquals("", ParserUtils.trimUrl(new StringBuilder("url()")));

        assertEquals("test", ParserUtils.trimUrl(new StringBuilder("url('test')")));
        assertEquals("test", ParserUtils.trimUrl(new StringBuilder("url(\"test\")")));

        assertEquals("test", ParserUtils.trimUrl(new StringBuilder("url(   test \t )")));
    }
    /**
     * Expected values are the results of CSS.escape() in the browsers.
     */
    @Test
    public void serializeIdentifier() {
        assertNull(ParserUtils.serializeIdentifier(null));
        assertEquals("", ParserUtils.serializeIdentifier(""));

        // nothing to escape - no new string
        final String ident = "abc-DEF_123";
        assertSame(ident, ParserUtils.serializeIdentifier(ident));
        assertEquals("--", ParserUtils.serializeIdentifier("--"));
        assertEquals("-a", ParserUtils.serializeIdentifier("-a"));
        assertEquals("_1", ParserUtils.serializeIdentifier("_1"));
        assertEquals("é中😀", ParserUtils.serializeIdentifier("é中😀"));

        // special chars
        assertEquals("a\\ b", ParserUtils.serializeIdentifier("a b"));
        assertEquals("a\\:b", ParserUtils.serializeIdentifier("a:b"));
        assertEquals("a\\.b", ParserUtils.serializeIdentifier("a.b"));
        assertEquals("a\\#b", ParserUtils.serializeIdentifier("a#b"));
        assertEquals("a\\/b", ParserUtils.serializeIdentifier("a/b"));
        assertEquals("a\\\"b", ParserUtils.serializeIdentifier("a\"b"));
        assertEquals("a\\'b", ParserUtils.serializeIdentifier("a'b"));
        assertEquals("a\\\\b", ParserUtils.serializeIdentifier("a\\b"));
        assertEquals("\\[a\\]", ParserUtils.serializeIdentifier("[a]"));
        assertEquals("\\(\\)\\{\\}\\,\\>\\+\\~\\*\\|\\=\\!\\@\\$\\%\\^\\&\\;\\`\\?\\<",
                ParserUtils.serializeIdentifier("(){},>+~*|=!@$%^&;`?<"));

        // digits at the start
        assertEquals("\\31 23", ParserUtils.serializeIdentifier("123"));
        assertEquals("\\30 ", ParserUtils.serializeIdentifier("0"));
        assertEquals("-\\31 x", ParserUtils.serializeIdentifier("-1x"));
        assertEquals("--1x", ParserUtils.serializeIdentifier("--1x"));
        assertEquals("_1x", ParserUtils.serializeIdentifier("_1x"));
        assertEquals("a1", ParserUtils.serializeIdentifier("a1"));

        // single dash
        assertEquals("\\-", ParserUtils.serializeIdentifier("-"));

        // control chars
        assertEquals("�", ParserUtils.serializeIdentifier("\u0000"));
        assertEquals("a�b", ParserUtils.serializeIdentifier("a\u0000b"));
        assertEquals("\\1 ", ParserUtils.serializeIdentifier("\u0001"));
        assertEquals("a\\9 b", ParserUtils.serializeIdentifier("a\tb"));
        assertEquals("a\\a b", ParserUtils.serializeIdentifier("a\nb"));
        assertEquals("\\1f ", ParserUtils.serializeIdentifier("\u001f"));
        assertEquals("\\7f ", ParserUtils.serializeIdentifier("\u007f"));
        assertEquals("\u0080", ParserUtils.serializeIdentifier("\u0080"));
    }
}
