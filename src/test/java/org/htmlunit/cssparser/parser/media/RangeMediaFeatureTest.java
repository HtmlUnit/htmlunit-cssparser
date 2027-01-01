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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.htmlunit.cssparser.ErrorHandler;
import org.htmlunit.cssparser.dom.CSSStyleSheetImpl;
import org.htmlunit.cssparser.dom.MediaListImpl;
import org.htmlunit.cssparser.parser.AbstractCSSParserTest;
import org.htmlunit.cssparser.parser.CSSOMParser;
import org.htmlunit.cssparser.parser.media.RangeMediaFeature.Operator;
import org.junit.jupiter.api.Test;

/**
 * Testcases for {@link RangeMediaFeature}.
 *
 * @author Ronald Brill
 */
public class RangeMediaFeatureTest extends AbstractCSSParserTest {

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void less() throws Exception {
        mediaList("(width < 740px)", "(width < 740px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withoutBlanks() throws Exception {
        mediaList("(width<740px)", "(width < 740px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void lessOrEqual() throws Exception {
        mediaList("(width <= 740px)", "(width <= 740px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void greater() throws Exception {
        mediaList("(width > 740px)", "(width > 740px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void greaterOrEqual() throws Exception {
        mediaList("(width >= 740px)", "(width >= 740px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void equal() throws Exception {
        mediaList("(width = 740px)", "(width = 740px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void valueFirst() throws Exception {
        mediaList("(740px > width)", "(740px > width)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void valueFirstWithoutBlanks() throws Exception {
        mediaList("(740px>=width)", "(740px >= width)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void twoValues() throws Exception {
        mediaList("(400px <= width < 700px)", "(400px <= width < 700px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void twoValuesGreater() throws Exception {
        mediaList("(700px > width >= 400px)", "(700px > width >= 400px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void ratio() throws Exception {
        mediaList("(aspect-ratio > 16/9)", "(aspect-ratio > 16 / 9)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void ratioFirst() throws Exception {
        mediaList("(16/9 > aspect-ratio)", "(16 / 9 > aspect-ratio)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void calc() throws Exception {
        mediaList("(width > calc(5px + 1em))", "(width > calc(5px + 1em))");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void screenAnd() throws Exception {
        mediaList("screen and (width > 3px)", "screen and (width > 3px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void not() throws Exception {
        mediaList("not (width > 3px)", "not (width > 3px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void and() throws Exception {
        mediaList("(width > 3px) and (min-height: 4px)", "(width > 3px) and (min-height: 4px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void list() throws Exception {
        mediaList("(width > 3px), print", "(width > 3px), print");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void mixedDirection() throws Exception {
        invalidMediaList("(10px < width > 5px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void twoValuesEqual() throws Exception {
        invalidMediaList("(10px = width = 10px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void blankInsideOperator() throws Exception {
        invalidMediaList("(width < = 700px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withoutValue() throws Exception {
        invalidMediaList("(width <)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withoutFeature() throws Exception {
        invalidMediaList("(< 3px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void equalTwice() throws Exception {
        invalidMediaList("(width == 3px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void wrongOperator() throws Exception {
        invalidMediaList("(width => 3px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void onlyValue() throws Exception {
        invalidMediaList("(3px)");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void values() throws Exception {
        final RangeMediaFeature feature = feature("(400px <= width < 700px)");
        assertEquals("width", feature.getName());
        assertEquals("400px", feature.getLeftValue().getCssText());
        assertEquals(Operator.LESS_OR_EQUAL, feature.getLeftOperator());
        assertEquals(Operator.LESS, feature.getRightOperator());
        assertEquals("700px", feature.getRightValue().getCssText());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void valuesOnlyRight() throws Exception {
        final RangeMediaFeature feature = feature("(width < 700px)");
        assertNull(feature.getLeftValue());
        assertNull(feature.getLeftOperator());
        assertEquals(Operator.LESS, feature.getRightOperator());
        assertEquals("700px", feature.getRightValue().getCssText());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void valuesOnlyLeft() throws Exception {
        final RangeMediaFeature feature = feature("(700px > width)");
        assertEquals("700px", feature.getLeftValue().getCssText());
        assertEquals(Operator.GREATER, feature.getLeftOperator());
        assertNull(feature.getRightOperator());
        assertNull(feature.getRightValue());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void operatorMatches() throws Exception {
        assertTrue(Operator.LESS.matches(1, 2));
        assertFalse(Operator.LESS.matches(2, 2));
        assertTrue(Operator.LESS_OR_EQUAL.matches(2, 2));
        assertFalse(Operator.LESS_OR_EQUAL.matches(3, 2));
        assertTrue(Operator.EQUAL.matches(2, 2));
        assertFalse(Operator.EQUAL.matches(1, 2));
        assertTrue(Operator.GREATER_OR_EQUAL.matches(2, 2));
        assertFalse(Operator.GREATER_OR_EQUAL.matches(1, 2));
        assertTrue(Operator.GREATER.matches(3, 2));
        assertFalse(Operator.GREATER.matches(2, 2));
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void mediaRule() throws Exception {
        final CSSStyleSheetImpl sheet = parse("@media (width<740px) { h1 { color: red } }");
        assertEquals("@media (width < 740px) {\n  h1 { color: red; }\n}",
                        sheet.getCssRules().getRules().get(0).getCssText());
    }

    private static RangeMediaFeature feature(final String css) throws Exception {
        return (RangeMediaFeature) mediaList(css, css).getMediaQueries().get(0).getProperties().get(0);
    }

    private static MediaQueryList mediaList(final String css, final String expected) throws Exception {
        final ErrorHandler errorHandler = new ErrorHandler();
        final CSSOMParser parser = new CSSOMParser();
        parser.setErrorHandler(errorHandler);

        final MediaQueryList list = parser.parseMedia(css);

        assertEquals(0, errorHandler.getErrorCount());
        assertEquals(expected, new MediaListImpl(list).getMediaText());
        return list;
    }

    private static void invalidMediaList(final String css) throws Exception {
        final ErrorHandler errorHandler = new ErrorHandler();
        final CSSOMParser parser = new CSSOMParser();
        parser.setErrorHandler(errorHandler);

        parser.parseMedia(css);
        assertEquals(1, errorHandler.getErrorCount());
    }
}
