/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import java.util.List;
import java.util.Iterator;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class JoinFunction extends BaseFunction {
  public JoinFunction() {
    super(
      ArgumentConstraints.typeOf(JmesPathType.STRING),
      ArgumentConstraints.arrayOf(ArgumentConstraints.typeOf(JmesPathType.STRING))
    );
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    T glue = arguments.get(0).value();
    T components = arguments.get(1).value();
    Iterator<T> values = runtime.toList(components).iterator();
    if (values.hasNext()) {
      StringBuilder buffer = new StringBuilder();
      String glueString = runtime.toString(glue);
      buffer.append(runtime.toString(values.next()));
      while (values.hasNext()) {
        buffer.append(glueString);
        buffer.append(runtime.toString(values.next()));
      }
      return runtime.createString(buffer.toString());
    } else {
      return runtime.createString("");
    }
  }
}
