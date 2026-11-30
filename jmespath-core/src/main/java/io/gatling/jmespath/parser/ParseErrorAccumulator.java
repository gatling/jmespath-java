/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.parser;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

public class ParseErrorAccumulator extends BaseErrorListener implements Iterable<ParseError> {
  private final List<ParseError> errors;

  public ParseErrorAccumulator() {
    this.errors = new LinkedList<>();
  }

  @Override
  public Iterator<ParseError> iterator() {
    return errors.iterator();
  }

  public boolean isEmpty() {
    return errors.isEmpty();
  }

  @Override
  public void syntaxError(
      Recognizer<?, ?> recognizer,
      Object offendingSymbol,
      int line,
      int charPositionInLine,
      String msg,
      RecognitionException e) {
    errors.add(
        new ParseError(
            String.format("syntax error %s", msg),
            position(recognizer, offendingSymbol, charPositionInLine)));
  }

  /**
   * ANTLR reports the column within the current line, but expressions may span several lines, so
   * this returns the offset in the whole expression.
   */
  private static int position(
      Recognizer<?, ?> recognizer, Object offendingSymbol, int charPositionInLine) {
    if (offendingSymbol instanceof Token) {
      return ((Token) offendingSymbol).getStartIndex();
    } else if (recognizer instanceof Lexer) {
      return ((Lexer) recognizer)._tokenStartCharIndex;
    } else {
      return charPositionInLine;
    }
  }

  public void parseError(String msg, int charPositionInLine) {
    errors.add(new ParseError(msg, charPositionInLine));
  }
}
