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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.htmlunit.cssparser.dom.AbstractCSSRuleImpl;
import org.htmlunit.cssparser.dom.CSSFontFaceRuleImpl;
import org.htmlunit.cssparser.dom.CSSMediaRuleImpl;
import org.htmlunit.cssparser.dom.CSSRuleListImpl;
import org.htmlunit.cssparser.dom.CSSStyleRuleImpl;
import org.htmlunit.cssparser.dom.CSSStyleSheetImpl;
import org.htmlunit.cssparser.dom.CSSValueImpl;
import org.htmlunit.cssparser.dom.MediaListImpl;
import org.htmlunit.cssparser.dom.Property;
import org.htmlunit.cssparser.parser.AbstractCSSParserTest;
import org.htmlunit.cssparser.parser.LexicalUnit;
import org.htmlunit.cssparser.parser.LexicalUnit.LexicalUnitType;
import org.htmlunit.cssparser.parser.LexicalUnitImpl;
import org.junit.jupiter.api.Test;

/**
 * @author Ronald Brill
 */
public class CSS3MediaTest extends AbstractCSSParserTest {

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void mediaConditions() throws Exception {
        final String css = "@media screen and (max-width: 30em) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        final AbstractCSSRuleImpl cssRule = sheet.getCssRules().getRules().get(0);
        assertTrue(cssRule instanceof CSSMediaRuleImpl);

        final MediaListImpl mediaList = ((CSSMediaRuleImpl) cssRule).getMediaList();
        assertEquals("screen and (max-width: 30em)", mediaList.getMediaText());
        assertEquals(1, mediaList.getLength());

        assertEquals("screen", mediaList.mediaQuery(0).getMedia());
        assertEquals("screen and (max-width: 30em)", mediaList.mediaQuery(0).toString());
        assertEquals(1, mediaList.mediaQuery(0).getProperties().size());
        assertEquals("max-width: 30em", mediaList.mediaQuery(0).getProperties().get(0).toString());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void withoutValue() throws Exception {
        final String css = "@media screen and (color) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        final AbstractCSSRuleImpl cssRule = sheet.getCssRules().getRules().get(0);
        assertTrue(cssRule instanceof CSSMediaRuleImpl);

        final MediaListImpl mediaList = ((CSSMediaRuleImpl) cssRule).getMediaList();
        assertEquals("screen and (color)", mediaList.getMediaText());
        assertEquals(1, mediaList.getLength());

        assertEquals("screen", mediaList.mediaQuery(0).getMedia());
        assertEquals("screen and (color)", mediaList.mediaQuery(0).toString());
        assertEquals(1, mediaList.mediaQuery(0).getProperties().size());
        assertEquals("color", mediaList.mediaQuery(0).getProperties().get(0).toString());
    }

    /**
     * see http://keithclark.co.uk/articles/moving-ie-specific-css-into-media-blocks/media-tests/.
     * @throws Exception if any error occurs
     */
    @Test
    public void mediaBlockHacks() throws Exception {
        // TODO have to check this in more detail
        String css = "@media\\0 { h1 { color: red } }";
        CSSStyleSheetImpl sheet = parse(css, 0, 0, 0);
        assertEquals(1, sheet.getCssRules().getLength());

        css = "@media\\9 { h1 { color: red } }";
        sheet = parse(css, 0, 0, 0);
        assertEquals(1, sheet.getCssRules().getLength());

        css = "@media screen\\0 { h1 { color: red } }";
        sheet = parse(css, 0, 0, 0);
        assertEquals(1, sheet.getCssRules().getLength());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void only() throws Exception {
        final String css = "@media only screen and (color) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        final AbstractCSSRuleImpl cssRule = sheet.getCssRules().getRules().get(0);
        assertTrue(cssRule instanceof CSSMediaRuleImpl);

        final MediaListImpl mediaList = ((CSSMediaRuleImpl) cssRule).getMediaList();
        assertEquals("only screen and (color)", mediaList.getMediaText());
        assertEquals(1, mediaList.getLength());

        assertEquals("screen", mediaList.mediaQuery(0).getMedia());
        assertEquals("only screen and (color)", mediaList.mediaQuery(0).toString());
        assertFalse(mediaList.mediaQuery(0).isNot());
        assertTrue(mediaList.mediaQuery(0).isOnly());
        assertEquals(1, mediaList.mediaQuery(0).getProperties().size());
        assertEquals("color", mediaList.mediaQuery(0).getProperties().get(0).toString());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void not() throws Exception {
        final String css = "@media not screen and (color) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        final AbstractCSSRuleImpl cssRule = sheet.getCssRules().getRules().get(0);
        assertTrue(cssRule instanceof CSSMediaRuleImpl);

        final MediaListImpl mediaList = ((CSSMediaRuleImpl) cssRule).getMediaList();
        assertEquals("not screen and (color)", mediaList.getMediaText());
        assertEquals(1, mediaList.getLength());

        assertEquals("screen", mediaList.mediaQuery(0).getMedia());
        assertEquals("not screen and (color)", mediaList.mediaQuery(0).toString());
        assertTrue(mediaList.mediaQuery(0).isNot());
        assertFalse(mediaList.mediaQuery(0).isOnly());
        assertEquals(1, mediaList.mediaQuery(0).getProperties().size());
        assertEquals("color", mediaList.mediaQuery(0).getProperties().get(0).toString());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void dpi() throws Exception {
        final String css = "@media not screen and (min-resolution: 300dpi) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        final AbstractCSSRuleImpl cssRule = sheet.getCssRules().getRules().get(0);
        assertTrue(cssRule instanceof CSSMediaRuleImpl);

        final MediaListImpl mediaList = ((CSSMediaRuleImpl) cssRule).getMediaList();
        assertEquals("not screen and (min-resolution: 300dpi)", mediaList.getMediaText());
        assertEquals(1, mediaList.getLength());

        assertEquals("screen", mediaList.mediaQuery(0).getMedia());
        assertEquals("not screen and (min-resolution: 300dpi)", mediaList.mediaQuery(0).toString());
        assertEquals(1, mediaList.mediaQuery(0).getProperties().size());

        final Property prop = mediaList.mediaQuery(0).getProperties().get(0);
        assertEquals("min-resolution: 300dpi", prop.toString());
        assertEquals("min-resolution", prop.getName());
        final CSSValueImpl valueImpl = prop.getValue();
        final LexicalUnit unitImpl = (LexicalUnitImpl) valueImpl.getValue();
        assertEquals(LexicalUnitType.DIMENSION, unitImpl.getLexicalUnitType());
        assertEquals(300, unitImpl.getDoubleValue(), 0.000001);
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void dpcm() throws Exception {
        final String css = "@media not screen and (min-resolution: 11.8dpcm) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        final AbstractCSSRuleImpl cssRule = sheet.getCssRules().getRules().get(0);
        assertTrue(cssRule instanceof CSSMediaRuleImpl);

        final MediaListImpl mediaList = ((CSSMediaRuleImpl) cssRule).getMediaList();
        assertEquals("not screen and (min-resolution: 11.8dpcm)", mediaList.getMediaText());
        assertEquals(1, mediaList.getLength());

        assertEquals("screen", mediaList.mediaQuery(0).getMedia());
        assertEquals("not screen and (min-resolution: 11.8dpcm)", mediaList.mediaQuery(0).toString());
        assertEquals(1, mediaList.mediaQuery(0).getProperties().size());

        final Property prop = mediaList.mediaQuery(0).getProperties().get(0);
        assertEquals("min-resolution: 11.8dpcm", prop.toString());
        assertEquals("min-resolution", prop.getName());
        final CSSValueImpl valueImpl = prop.getValue();
        final LexicalUnit unitImpl = (LexicalUnitImpl) valueImpl.getValue();
        assertEquals(LexicalUnitType.DIMENSION, unitImpl.getLexicalUnitType());
        assertEquals(11.8, unitImpl.getDoubleValue(), 0.000001);
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void onlyAndAnd() throws Exception {
        final String css =
                "@media only screen and (max-width: 735px) and (max-device-width: 768px) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        final AbstractCSSRuleImpl cssRule = sheet.getCssRules().getRules().get(0);
        assertTrue(cssRule instanceof CSSMediaRuleImpl);

        final MediaListImpl mediaListImpl = ((CSSMediaRuleImpl) cssRule).getMediaList();
        assertEquals("only screen and (max-width: 735px) and (max-device-width: 768px)",
                mediaListImpl.getMediaText());
        assertEquals(1, mediaListImpl.getLength());
        assertEquals("screen", mediaListImpl.mediaQuery(0).getMedia());
        assertEquals("only screen and (max-width: 735px) and (max-device-width: 768px)",
                mediaListImpl.mediaQuery(0).toString());
        assertEquals(2, mediaListImpl.mediaQuery(0).getProperties().size());

        Property prop = mediaListImpl.mediaQuery(0).getProperties().get(0);
        assertEquals("max-width: 735px", prop.toString());
        assertEquals("max-width", prop.getName());
        CSSValueImpl valueImpl = prop.getValue();
        LexicalUnit unitImpl = (LexicalUnitImpl) valueImpl.getValue();
        assertEquals(LexicalUnitType.PIXEL, unitImpl.getLexicalUnitType());
        assertEquals(735, unitImpl.getIntegerValue(), 0.000001);

        prop = mediaListImpl.mediaQuery(0).getProperties().get(1);
        assertEquals("max-device-width: 768px", prop.toString());
        assertEquals("max-device-width", prop.getName());
        valueImpl = prop.getValue();
        unitImpl = (LexicalUnitImpl) valueImpl.getValue();
        assertEquals(LexicalUnitType.PIXEL, unitImpl.getLexicalUnitType());
        assertEquals(768, unitImpl.getIntegerValue(), 0.000001);
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void allShorthand() throws Exception {
        // all and (color)
        final String css = "@media (color) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        assertEquals(1, sheet.getCssRules().getLength());

        assertEquals(1, sheet.getMedia().getLength());
        assertEquals("", sheet.getMedia().toString());

        final AbstractCSSRuleImpl cssRule = sheet.getCssRules().getRules().get(0);
        assertTrue(cssRule instanceof CSSMediaRuleImpl);

        final MediaListImpl mediaListImpl = ((CSSMediaRuleImpl) cssRule).getMediaList();
        assertEquals("(color)", mediaListImpl.getMediaText());
        assertEquals(1, mediaListImpl.getLength());
        assertEquals("all", mediaListImpl.mediaQuery(0).getMedia());
        assertEquals("(color)", mediaListImpl.mediaQuery(0).toString());
        assertEquals(1, mediaListImpl.mediaQuery(0).getProperties().size());
        assertEquals("color", mediaListImpl.mediaQuery(0).getProperties().get(0).toString());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void parseMedia() throws Exception {
        final String css = "speech and (min-device-width: 800px)";
        final MediaQueryList mediaList = parseMedia(css, 0, 0, 0);

        assertEquals(1, mediaList.getLength());
        assertEquals("speech", mediaList.toString());

        final MediaQuery mediaQuery = mediaList.getMediaQueries().get(0);
        assertEquals("speech", mediaQuery.getMedia());
        final List<Property> properties = mediaQuery.getProperties();
        assertEquals(1, properties.size());
        assertEquals("min-device-width: 800px", properties.get(0).toString());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void parseMediaComplexRule() throws Exception {
        final String css = "only screen and (max-width: 735px) and (max-device-width: 768px), print,"
                + "aural and (device-aspect-ratio: 16/9)";
        final MediaQueryList mediaList = parseMedia(css, 0, 0, 0);

        assertEquals(3, mediaList.getLength());
        assertEquals("screen, print, aural", mediaList.toString());

        MediaQuery mediaQuery = mediaList.getMediaQueries().get(0);
        assertEquals("screen", mediaQuery.getMedia());
        List<Property> properties = mediaQuery.getProperties();
        assertEquals(2, properties.size());
        assertEquals("max-width: 735px", properties.get(0).toString());
        assertEquals("max-device-width: 768px", properties.get(1).toString());

        mediaQuery = mediaList.getMediaQueries().get(1);
        assertEquals("print", mediaQuery.getMedia());
        properties = mediaQuery.getProperties();
        assertEquals(0, properties.size());

        mediaQuery = mediaList.getMediaQueries().get(2);
        assertEquals("aural", mediaQuery.getMedia());
        properties = mediaQuery.getProperties();
        assertEquals("device-aspect-ratio: 16 / 9", properties.get(0).toString());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidMediaRule_isSkipped_andFollowingRulesStillParsed() throws Exception {
        final String css =
              "@media screen and (max-width: 30em { h1 { color: red } }\n"  // missing ')'
            + "p { color: blue; }\n";

        // Expect: 1 error (invalid media rule), 0 fatal, and at least 1 warning (skip).
        // If your ErrorHandler counts the skip warning, keep warn=1; otherwise use warn=0.
        final CSSStyleSheetImpl sheet = parse(css, 1, 0, 1);

        final CSSRuleListImpl rules = sheet.getCssRules();
        // The invalid @media should be skipped, leaving the 'p { ... }' rule.
        assertEquals(1, rules.getLength());

        final AbstractCSSRuleImpl rule = rules.getRules().get(0);
        assertTrue(rule instanceof CSSStyleRuleImpl);
        assertEquals("p { color: blue; }", rule.getCssText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void validMediaRule_thenInvalidInnerContent_skipsBlock_andContinues() throws Exception {
        final String css =
              "@media screen { h1 { color: red; } abc } }\n"
            + "p { color: blue; }";

        final CSSStyleSheetImpl sheet = parse(css, 1, 0, 1);

        final CSSRuleListImpl rules = sheet.getCssRules();
        // Depending on how inner errors are handled, you may still keep the @media rule.
        // The key expectation: parsing continues and p{...} exists.
        assertEquals(2, rules.getLength());

        assertTrue(rules.getRules().get(0) instanceof CSSMediaRuleImpl);
        assertTrue(rules.getRules().get(1) instanceof CSSStyleRuleImpl);
        assertEquals("p { color: blue; }", rules.getRules().get(1).getCssText());
    }

    /**
     * {@code @font-face} is allowed inside {@code @media}.
     * Before the fix the whole media rule was dropped and the nested
     * style rule leaked out to the top level.
     * @throws Exception if any error occurs
     */
    @Test
    public void fontFaceInsideMedia() throws Exception {
        final String css =
              "@media screen {\n"
            + "  @font-face { font-family: Gentium; src: url(Gentium.woff) }\n"
            + "  h1 { color: red }\n"
            + "}\n"
            + "p { color: blue }";

        final CSSStyleSheetImpl sheet = parse(css);
        final CSSRuleListImpl rules = sheet.getCssRules();
        assertEquals(2, rules.getLength());

        assertTrue(rules.getRules().get(0) instanceof CSSMediaRuleImpl);
        final CSSMediaRuleImpl mediaRule = (CSSMediaRuleImpl) rules.getRules().get(0);
        assertEquals("screen", mediaRule.getMediaList().getMediaText());

        final CSSRuleListImpl innerRules = mediaRule.getCssRules();
        assertEquals(2, innerRules.getLength());
        assertTrue(innerRules.getRules().get(0) instanceof CSSFontFaceRuleImpl);
        assertEquals("@font-face { font-family: Gentium; src: url(\"Gentium.woff\"); }",
                innerRules.getRules().get(0).getCssText());
        assertTrue(innerRules.getRules().get(1) instanceof CSSStyleRuleImpl);
        assertEquals("h1 { color: red; }", innerRules.getRules().get(1).getCssText());

        assertTrue(rules.getRules().get(1) instanceof CSSStyleRuleImpl);
        assertEquals("p { color: blue; }", rules.getRules().get(1).getCssText());
    }

    /**
     * An invalid {@code @font-face} inside {@code @media} must not
     * break the media rule or the following rules.
     * @throws Exception if any error occurs
     */
    @Test
    public void invalidFontFaceInsideMedia() throws Exception {
        final String css =
              "@media screen {\n"
            + "  @font-face { font-family: Gentium; ) }\n"
            + "  h1 { color: red }\n"
            + "}\n"
            + "p { color: blue }";

        final CSSStyleSheetImpl sheet = parse(css, 1, 0, 1);
        final CSSRuleListImpl rules = sheet.getCssRules();
        assertEquals(2, rules.getLength());

        final CSSMediaRuleImpl mediaRule = (CSSMediaRuleImpl) rules.getRules().get(0);
        final CSSRuleListImpl innerRules = mediaRule.getCssRules();
        assertEquals(2, innerRules.getLength());
        assertEquals("@font-face { font-family: Gentium; }", innerRules.getRules().get(0).getCssText());
        assertEquals("h1 { color: red; }", innerRules.getRules().get(1).getCssText());

        assertEquals("p { color: blue; }", rules.getRules().get(1).getCssText());
    }

    /**
     * Media Queries Level 4: {@code not} followed by a media condition
     * without a media type.
     * @throws Exception if any error occurs
     */
    @Test
    public void notMediaCondition() throws Exception {
        final String css = "@media not (color) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        final AbstractCSSRuleImpl cssRule = sheet.getCssRules().getRules().get(0);
        assertTrue(cssRule instanceof CSSMediaRuleImpl);

        final MediaListImpl mediaList = ((CSSMediaRuleImpl) cssRule).getMediaList();
        assertEquals("not (color)", mediaList.getMediaText());
        assertEquals(1, mediaList.getLength());

        final MediaQuery mq = mediaList.mediaQuery(0);
        assertEquals("all", mq.getMedia());
        assertEquals("not (color)", mq.toString());
        assertTrue(mq.isNot());
        assertFalse(mq.isOnly());
        assertEquals(1, mq.getProperties().size());
        assertEquals("color", mq.getProperties().get(0).toString());

        assertEquals("@media not (color) {\n  h1 { color: red; }\n}", cssRule.getCssText());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void notMediaConditionWithValue() throws Exception {
        final MediaQueryList mediaList = parseMedia("not (max-width: 30em)", 0, 0, 0);
        assertEquals(1, mediaList.getMediaQueries().size());

        final MediaQuery mq = mediaList.getMediaQueries().get(0);
        assertTrue(mq.isNot());
        assertEquals("not (max-width: 30em)", mq.toString());
        assertEquals("max-width: 30em", mq.getProperties().get(0).toString());
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void notMediaConditionWhitespace() throws Exception {
        MediaQueryList mediaList = parseMedia("not   ( color )", 0, 0, 0);
        assertEquals("not (color)", mediaList.getMediaQueries().get(0).toString());

        mediaList = parseMedia("not\t(\ncolor\n)", 0, 0, 0);
        assertEquals("not (color)", mediaList.getMediaQueries().get(0).toString());

        // without whitespace 'not(' is a function token (like in browsers this
        // is not the 'not' keyword)
        parseMedia("not(color)", 1, 0, 0);
    }

    /**
     * @throws Exception if any error occurs
     */
    @Test
    public void notMediaConditionInList() throws Exception {
        final String css = "@media screen, not (hover), print and (color) { h1 { color: red } }";
        final CSSStyleSheetImpl sheet = parse(css);
        final CSSMediaRuleImpl mediaRule = (CSSMediaRuleImpl) sheet.getCssRules().getRules().get(0);

        final MediaListImpl mediaList = mediaRule.getMediaList();
        assertEquals("screen, not (hover), print and (color)", mediaList.getMediaText());
        assertEquals(3, mediaList.getLength());

        assertFalse(mediaList.mediaQuery(0).isNot());
        assertTrue(mediaList.mediaQuery(1).isNot());
        assertEquals("all", mediaList.mediaQuery(1).getMedia());
        assertFalse(mediaList.mediaQuery(2).isNot());
    }

    /**
     * The existing forms with a media type must still work.
     * @throws Exception if any error occurs
     */
    @Test
    public void notAndOnlyWithMediaTypeUnchanged() throws Exception {
        MediaQueryList mediaList = parseMedia("not screen", 0, 0, 0);
        MediaQuery mq = mediaList.getMediaQueries().get(0);
        assertTrue(mq.isNot());
        assertEquals("screen", mq.getMedia());
        assertEquals("not screen", mq.toString());

        mediaList = parseMedia("not screen and (color)", 0, 0, 0);
        assertEquals("not screen and (color)", mediaList.getMediaQueries().get(0).toString());

        mediaList = parseMedia("only screen and (color)", 0, 0, 0);
        mq = mediaList.getMediaQueries().get(0);
        assertTrue(mq.isOnly());
        assertEquals("only screen and (color)", mq.toString());

        mediaList = parseMedia("(color) and (hover)", 0, 0, 0);
        mq = mediaList.getMediaQueries().get(0);
        assertFalse(mq.isNot());
        assertEquals("(color) and (hover)", mq.toString());
    }

    /**
     * Per Media Queries Level 4 {@code not} negates exactly one condition;
     * {@code not (a) and (b)} is invalid (it would have to be written as
     * {@code not ((a) and (b))}).
     * @throws Exception if any error occurs
     */
    @Test
    public void notMediaConditionFollowedByAndIsInvalid() throws Exception {
        final String css = "@media not (color) and (hover) { h1 { color: red } }\n"
                + "p { color: blue }";
        final CSSStyleSheetImpl sheet = parse(css, 1, 0, 1);

        // like for other junk after a valid media query (e.g. "@media screen foo {...}")
        // an empty media rule may remain; the content of the block must not be applied
        final CSSRuleListImpl rules = sheet.getCssRules();
        for (final AbstractCSSRuleImpl rule : rules.getRules()) {
            if (rule instanceof CSSMediaRuleImpl) {
                assertEquals(0, ((CSSMediaRuleImpl) rule).getCssRules().getLength());
            }
        }
        final AbstractCSSRuleImpl last = rules.getRules().get(rules.getLength() - 1);
        assertEquals("p { color: blue; }", last.getCssText());
    }
}
