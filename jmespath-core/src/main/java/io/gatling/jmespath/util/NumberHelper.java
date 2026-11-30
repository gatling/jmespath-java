/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.util;

/**
 * Helpers for working with the {@link Number}s returned by runtimes.
 */
public final class NumberHelper {
  /** 2^63: doubles with a smaller magnitude fit in a long. */
  private static final double LONG_RANGE_LIMIT = 0x1p63;

  private NumberHelper() { }

  /**
   * Returns true when the number is a {@link Long}, {@link Integer},
   * {@link Short} or {@link Byte}, that is when {@link Number#longValue} is
   * exact.
   */
  public static boolean isIntegral(Number n) {
    return n instanceof Long || n instanceof Integer || n instanceof Short || n instanceof Byte;
  }

  /**
   * Returns true when the double has no fractional part and fits in a long.
   */
  public static boolean fitsInLong(double d) {
    return d == Math.rint(d) && Math.abs(d) < LONG_RANGE_LIMIT;
  }
}
