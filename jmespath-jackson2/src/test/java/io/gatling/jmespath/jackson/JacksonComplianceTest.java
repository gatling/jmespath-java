/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.jackson;

import com.fasterxml.jackson.databind.JsonNode;
import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathComplianceTest;

public class JacksonComplianceTest extends JmesPathComplianceTest<JsonNode> {
  private final Adapter<JsonNode> runtime = new JacksonRuntime();

  @Override
  protected Adapter<JsonNode> runtime() {
    return runtime;
  }
}
