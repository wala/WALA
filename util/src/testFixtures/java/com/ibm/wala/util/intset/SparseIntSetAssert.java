package com.ibm.wala.util.intset;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.Assertions;

public class SparseIntSetAssert extends AbstractIntSetAssert<SparseIntSetAssert, SparseIntSet> {

  public SparseIntSetAssert(final SparseIntSet actual) {
    super(actual, SparseIntSetAssert.class);
  }

  @CheckReturnValue
  public static SparseIntSetAssert assertThat(SparseIntSet actual) {
    return new SparseIntSetAssert(actual);
  }

  @Override
  public SparseIntSetAssert containsExactlyInOrder(int... expectedElements) {
    isNotNull();
    Assertions.assertThat(actual.toIntArray()).containsExactly(expectedElements);
    return this;
  }
}
