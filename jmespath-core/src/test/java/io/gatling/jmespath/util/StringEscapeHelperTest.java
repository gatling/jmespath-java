/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.util;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

public class StringEscapeHelperTest {
  @Test
  public void nothingIsUnescapedByDefault() {
    StringEscapeHelper escapeHelper = new StringEscapeHelper(false);
    String unescaped = escapeHelper.unescape("hello\\u0020world\\n");
    assertThat(unescaped, is("hello\\u0020world\\n"));
  }

  @Test
  public void unicodeEscapesCanBeUnescaped() {
    StringEscapeHelper escapeHelper = new StringEscapeHelper(true);
    String unescaped = escapeHelper.unescape("hello\\u0020world\\u000a");
    assertThat(unescaped, is("hello world\n"));
  }

  @Test
  public void escapesAreReplacedByTheirReplacements() {
    StringEscapeHelper escapeHelper =
        new StringEscapeHelper(
            'n', '\n',
            't', '\t',
            'x', '!');
    String unescaped = escapeHelper.unescape("\\thello\\nworld\\x");
    assertThat(unescaped, is("\thello\nworld!"));
  }

  @Test
  public void replacementsMustBePairs() {
    try {
      new StringEscapeHelper('x', 'x', 'y');
      fail("Expected IllegalArgumentException to be thrown");
    } catch (IllegalArgumentException iae) {
      assertThat(iae.getMessage(), is("Replacements must be even pairs"));
    }
  }

  @Test
  public void specialCharsAreEscaped() {
    StringEscapeHelper escapeHelper =
        new StringEscapeHelper(
            'n', '\n',
            't', '\t',
            'x', '!');
    String escaped = escapeHelper.escape("\thello\nworld!");
    assertThat(escaped, is("\\thello\\nworld\\x"));
  }

  @Test
  public void stringWithoutSpecialCharsIsNotModified() {
    StringEscapeHelper escapeHelper =
        new StringEscapeHelper(
            'n', '\n',
            't', '\t',
            'x', '!');
    String escaped = escapeHelper.escape("hello world");
    assertThat(escaped, is("hello world"));
  }
}
