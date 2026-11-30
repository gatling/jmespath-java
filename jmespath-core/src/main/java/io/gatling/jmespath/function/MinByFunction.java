/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

public class MinByFunction extends CompareByFunction {
  @Override
  protected boolean sortsBefore(int compareResult) {
    return compareResult < 0;
  }
}
