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
package org.htmlunit.cssparser.parser.media;

import org.htmlunit.cssparser.dom.CSSValueImpl;
import org.htmlunit.cssparser.dom.Property;

/**
 * A media feature in a range context, e.g. {@code (width < 740px)}, {@code (740px > width)},
 * or {@code (400px <= width <= 700px)}. The value of the property is the value on the right side.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://www.w3.org/TR/mediaqueries-4/#mq-range-context">
 *     Media Queries - Evaluating Media Features in a Range Context</a>
 */
public class RangeMediaFeature extends Property {

    private final CSSValueImpl leftValue_;
    private final Operator leftOperator_;
    private final Operator rightOperator_;

    /**
     * The comparison operators.
     */
    public enum Operator {
        /** Less than. */
        LESS("<"),

        /** Less than or equal. */
        LESS_OR_EQUAL("<="),

        /** Equal. */
        EQUAL("="),

        /** Greater than or equal. */
        GREATER_OR_EQUAL(">="),

        /** Greater than. */
        GREATER(">");

        private final String text_;

        Operator(final String text) {
            text_ = text;
        }

        /**
         * Compares two values.
         *
         * @param left the value on the left side
         * @param right the value on the right side
         * @return {@code true} if the comparison is true
         */
        public boolean matches(final double left, final double right) {
            return switch (this) {
                case LESS -> left < right;
                case LESS_OR_EQUAL -> left <= right;
                case EQUAL -> left == right;
                case GREATER_OR_EQUAL -> left >= right;
                case GREATER -> left > right;
            };
        }

        /**
         * Determines whether both operators can be used together for a range with two values; it is not possible
         * to mix less and greater, or to use equal.
         *
         * @param other the other operator
         * @return {@code true} if both operators have the same direction
         */
        public boolean isSameDirection(final Operator other) {
            return isLess() && other.isLess() || isGreater() && other.isGreater();
        }

        private boolean isLess() {
            return this == LESS || this == LESS_OR_EQUAL;
        }

        private boolean isGreater() {
            return this == GREATER || this == GREATER_OR_EQUAL;
        }

        /** {@inheritDoc} */
        @Override
        public String toString() {
            return text_;
        }
    }

    /**
     * Ctor.
     *
     * @param name the name of the feature
     * @param leftValue the value on the left side of the name or {@code null}
     * @param leftOperator the operator between the left value and the name or {@code null}
     * @param rightOperator the operator between the name and the right value or {@code null}
     * @param rightValue the value on the right side of the name or {@code null}
     */
    public RangeMediaFeature(final String name, final CSSValueImpl leftValue, final Operator leftOperator,
            final Operator rightOperator, final CSSValueImpl rightValue) {
        super(name, rightValue, false);
        leftValue_ = leftValue;
        leftOperator_ = leftOperator;
        rightOperator_ = rightOperator;
    }

    /**
     * Returns the value on the left side of the name.
     *
     * @return the value or {@code null}
     */
    public CSSValueImpl getLeftValue() {
        return leftValue_;
    }

    /**
     * Returns the operator between the left value and the name.
     *
     * @return the operator or {@code null}
     */
    public Operator getLeftOperator() {
        return leftOperator_;
    }

    /**
     * Returns the operator between the name and the right value.
     *
     * @return the operator or {@code null}
     */
    public Operator getRightOperator() {
        return rightOperator_;
    }

    /**
     * Returns the value on the right side of the name.
     *
     * @return the value or {@code null}
     */
    public CSSValueImpl getRightValue() {
        return getValue();
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder();
        if (leftOperator_ != null) {
            sb.append(leftValue_).append(' ').append(leftOperator_).append(' ');
        }
        sb.append(getName());
        if (rightOperator_ != null) {
            sb.append(' ').append(rightOperator_).append(' ').append(getRightValue());
        }
        return sb.toString();
    }
}
