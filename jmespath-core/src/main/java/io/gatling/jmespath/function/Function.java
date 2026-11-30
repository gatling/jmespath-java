/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import io.gatling.jmespath.Adapter;
import java.util.List;

/**
 * Represents the implementation of a function available in JMESPath expressions.
 *
 * <p>Custom function implementations should extend {@link BaseFunction} to get argument type
 * checking, etc.
 */
public interface Function {
  /**
   * Returns the name of the function.
   *
   * <p>The name is either automatically generated from the class name, or explicitly specified in
   * the constructor.
   */
  String name();

  /**
   * Returns the constraints to use when checking the list of arguments before the function is
   * called.
   */
  ArgumentConstraint argumentConstraints();

  /**
   * Call this function with a list of arguments.
   *
   * <p>The arguments can be either values or expressions, and their types will be checked before
   * proceeding with the call.
   *
   * @throws ArgumentTypeException when the function is called with arguments of the wrong type
   * @throws ArityException when the function is called with the wrong number of arguments
   */
  <T> T call(Adapter<T> runtime, List<FunctionArgument<T>> arguments);
}
