/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath;

/**
 * This enum represents the six value types defined in the JMESPath specification.
 */
public enum JmesPathType {
  NUMBER,
  STRING,
  BOOLEAN,
  ARRAY,
  OBJECT,
  NULL;

  @Override
  public String toString() {
    return name().toLowerCase();
  }
}
