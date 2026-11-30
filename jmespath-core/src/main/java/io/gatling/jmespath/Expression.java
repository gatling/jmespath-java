/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath;

/**
 * A compiled JMESPath expression that can be used to search a JSON-like structure.
 * <p>
 * Expression objects should be stateless and thread safe, but the exact details
 * are up to the concrete implementations.
 */
public interface Expression<T> {
  /**
   * Evaluate this expression against a JSON-like structure and return the result.
   */
  T search(T input);
}
