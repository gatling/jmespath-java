package io.burt.jmespath.function;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.burt.jmespath.Adapter;
import io.burt.jmespath.JmesPathType;

public class ToNumberFunction extends BaseFunction {
  /** The JSON number grammar, as required by the JMESPath specification. */
  private static final Pattern JSON_NUMBER = Pattern.compile("-?(?:0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");

  /** 2^63: doubles with a smaller magnitude fit in a long. */
  private static final double LONG_RANGE_LIMIT = 0x1p63;

  public ToNumberFunction() {
    super(ArgumentConstraints.anyValue());
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    T subject = arguments.get(0).value();
    JmesPathType subjectType = runtime.typeOf(subject);
    if (subjectType == JmesPathType.NUMBER) {
      return subject;
    } else if (subjectType == JmesPathType.STRING) {
      return parseNumber(runtime, runtime.toString(subject));
    } else {
      return runtime.createNull();
    }
  }

  private <T> T parseNumber(Adapter<T> runtime, String str) {
    Matcher matcher = JSON_NUMBER.matcher(str);
    if (!matcher.matches()) {
      return runtime.createNull();
    }
    boolean integer = matcher.group(1) == null && matcher.group(2) == null;
    if (integer) {
      try {
        return runtime.createNumber(Long.parseLong(str));
      } catch (NumberFormatException nfe) {
        // too large for a long, fall back to a double
      }
    }
    double d = Double.parseDouble(str);
    if (Double.isInfinite(d)) {
      return runtime.createNull();
    } else if (d == Math.rint(d) && Math.abs(d) < LONG_RANGE_LIMIT) {
      return runtime.createNumber((long) d);
    } else {
      return runtime.createNumber(d);
    }
  }
}
