package com.ibm.wala.util.intset;

import org.assertj.core.annotation.CheckReturnValue;

public class IntSetAssert extends AbstractIntSetAssert<IntSetAssert, IntSet> {

  public IntSetAssert(final IntSet actual) {
    super(actual, IntSetAssert.class);
  }

  @CheckReturnValue
  public static IntSetAssert assertThat(IntSet actual) {
    return new IntSetAssert(actual);
  }
}
