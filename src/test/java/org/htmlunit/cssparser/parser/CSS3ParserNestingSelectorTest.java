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
package org.htmlunit.cssparser.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.StringReader;

import org.htmlunit.cssparser.ErrorHandler;
import org.htmlunit.cssparser.dom.CSSRuleListImpl;
import org.htmlunit.cssparser.dom.CSSStyleSheetImpl;
import org.htmlunit.cssparser.parser.selector.SelectorList;
import org.htmlunit.cssparser.parser.selector.SelectorSpecificity;
import org.junit.jupiter.api.Test;

/**
 * Tests for the nesting selector ({@code &}).
 *
 * @author Ronald Brill
 */
public class CSS3ParserNestingSelectorTest extends AbstractCSSParserTest {

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void nesting() throws Exception {
        selector("&", "&", "0,0,0,0");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void child() throws Exception {
        selector("& > div", "& > div", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void childWithoutBlanks() throws Exception {
        selector("&>div", "& > div", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void descendant() throws Exception {
        selector("& div", "& div", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void sibling() throws Exception {
        selector("& ~ div", "& ~ div", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void adjacent() throws Exception {
        selector("& + div", "& + div", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void lastPart() throws Exception {
        selector("p > &", "p > &", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withClass() throws Exception {
        selector("&.k", "&.k", "0,0,1,0");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void classFirst() throws Exception {
        selector(".k&", "*.k&", "0,0,1,0");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withId() throws Exception {
        selector("&#i", "&#i", "0,1,0,0");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withAttribute() throws Exception {
        selector("&[a]", "&[a]", "0,0,1,0");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withPseudoClass() throws Exception {
        selector("&:first-child", "&:first-child", "0,0,1,0");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withPseudoElement() throws Exception {
        selector("&::before", "&::before", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withElement() throws Exception {
        selector("div&", "div&", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void universal() throws Exception {
        selector("*&", "&", "0,0,0,0");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void twice() throws Exception {
        selector("&&", "&&", "0,0,0,0");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void insideNot() throws Exception {
        selector(":not(&)", "*:not(&)", "0,0,0,0");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void insideIs() throws Exception {
        selector(":is(&, p)", "*:is(&, p)", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void list() throws Exception {
        selector("p, &", "p, &", "0,0,0,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void jenkins() throws Exception {
        selector("& > div > .a > .b", "& > div > *.a > *.b", "0,0,2,1");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void beforeElement() throws Exception {
        invalidSelector("&div");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withoutElement() throws Exception {
        invalidSelector("& >");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void combinatorFirst() throws Exception {
        invalidSelector("> &");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void afterPseudoElement() throws Exception {
        invalidSelector("div::before&");
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void styleSheet() throws Exception {
        final CSSStyleSheetImpl sheet = parse("& p { color: red; } h2 { color: blue; }");
        final CSSRuleListImpl rules = sheet.getCssRules();

        assertEquals(2, rules.getLength());
        assertEquals("& p { color: red; }", rules.getRules().get(0).getCssText());
        assertEquals("h2 { color: blue; }", rules.getRules().get(1).getCssText());
    }

    private static void selector(final String css, final String expected, final String specificity) throws Exception {
        final ErrorHandler errorHandler = new ErrorHandler();
        final CSSOMParser parser = new CSSOMParser();
        parser.setErrorHandler(errorHandler);

        final SelectorList selectors = parser.parseSelectors(css);

        assertEquals(0, errorHandler.getErrorCount());
        assertEquals(expected, selectors.toString());
        assertEquals(specificity, new SelectorSpecificity(selectors.get(0)).toString());
    }

    private static void invalidSelector(final String css) throws Exception {
        final ErrorHandler errorHandler = new ErrorHandler();
        final CSSOMParser parser = new CSSOMParser();
        parser.setErrorHandler(errorHandler);

        assertNull(parser.parseSelectors(css));
        assertEquals(1, errorHandler.getErrorCount());
    }
}
