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
package org.htmlunit.cssparser.parser.condition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/**
 * Testcases for {@link IdCondition}.
 * @author Ronald Brill
 */
public class IdConditionTest {

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withoutValue() throws Exception {
        final IdCondition c = new IdCondition(null, null);
        assertNull(c.getLocalName());
        assertNull(c.getValue());

        assertEquals("#", c.toString());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void emptyValue() throws Exception {
        final IdCondition c = new IdCondition("", null);
        assertNull(c.getLocalName());
        assertEquals("", c.getValue());

        assertEquals("#", c.toString());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withValue() throws Exception {
        final IdCondition c = new IdCondition("value", null);
        assertNull(c.getLocalName());
        assertEquals("value", c.getValue());

        assertEquals("#value", c.toString());
    }

    /**
     * The value is serialized as css identifier.
     * @throws Exception if any error occurs
     */
    @Test
    public void withValueToEscape() throws Exception {
        assertEquals("#a\\:b", new IdCondition("a:b", null).toString());
        assertEquals("#a\\ b", new IdCondition("a b", null).toString());
        assertEquals("#a\\\"b", new IdCondition("a\"b", null).toString());
        assertEquals("#a\\\\b", new IdCondition("a\\b", null).toString());
        assertEquals("#\\31 23", new IdCondition("123", null).toString());
        assertEquals("#\\-", new IdCondition("-", null).toString());
        assertEquals("#-\\31 x", new IdCondition("-1x", null).toString());
    }
}
