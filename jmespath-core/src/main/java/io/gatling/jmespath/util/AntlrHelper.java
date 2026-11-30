/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.util;

import org.antlr.v4.runtime.ANTLRErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ConsoleErrorListener;

import io.gatling.jmespath.parser.JmesPathLexer;
import io.gatling.jmespath.parser.JmesPathParser;

public class AntlrHelper {
  private AntlrHelper() { }

  private static JmesPathLexer createLexer(String input, ANTLRErrorListener errorListener) {
    JmesPathLexer lexer = new JmesPathLexer(CharStreams.fromString(input));
    lexer.removeErrorListener(ConsoleErrorListener.INSTANCE);
    lexer.addErrorListener(errorListener);
    return lexer;
  }

  public static JmesPathParser createParser(String input, ANTLRErrorListener errorListener) {
    JmesPathLexer lexer = createLexer(input, errorListener);
    CommonTokenStream tokens = new CommonTokenStream(lexer);
    JmesPathParser parser = new JmesPathParser(tokens);
    parser.removeErrorListener(ConsoleErrorListener.INSTANCE);
    parser.addErrorListener(errorListener);
    parser.setBuildParseTree(true);
    return parser;
  }
}