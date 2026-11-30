/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.jcf;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathComplianceTest;

public class JcfComplianceTest extends JmesPathComplianceTest<Object> {
  private final Adapter<Object> runtime = new JcfRuntime();

  @Override
  protected Adapter<Object> runtime() {
    return runtime;
  }
}
