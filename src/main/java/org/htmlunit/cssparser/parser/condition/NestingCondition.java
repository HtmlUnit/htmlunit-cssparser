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

import java.io.Serializable;

import org.htmlunit.cssparser.parser.AbstractLocatable;
import org.htmlunit.cssparser.parser.Locator;

/**
 * The nesting selector ({@code &}). Outside of a nested style rule this selects the same
 * elements as {@code :scope}, but the specificity is zero.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://www.w3.org/TR/css-nesting-1/#nest-selector">CSS Nesting - The Nesting Selector</a>
 */
public class NestingCondition extends AbstractLocatable implements Condition, Serializable {

    /**
     * Ctor.
     *
     * @param locator the locator
     */
    public NestingCondition(final Locator locator) {
        setLocator(locator);
    }

    /** {@inheritDoc} */
    @Override
    public ConditionType getConditionType() {
        return ConditionType.NESTING_CONDITION;
    }

    /** {@inheritDoc} */
    @Override
    public String getLocalName() {
        return null;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return null;
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "&";
    }
}
