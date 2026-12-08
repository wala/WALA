package com.ibm.wala.util.intset;

import org.assertj.core.api.Condition;

public class IntSetConditions {

  public static Condition<IntSet> sameValueAs(IntSet other) {
    return new Condition<>(actual -> actual.sameValue(other), "same value as %s", other);
  }

  public static Condition<IntSet> size(final int expectedSize) {
    return new Condition<>(actual -> actual.size() == expectedSize, "size %d", expectedSize);
  }

  public static Condition<IntSet> disjointFrom(IntSet other) {
    return new Condition<>(actual -> !actual.containsAny(other), "disjoint from %s", other);
  }

  public static Condition<IntSet> overlaps(IntSet other) {
    return new Condition<>(actual -> actual.containsAny(other), "overlaps %s", other);
  }

  public static Condition<IntSet> subsetOf(IntSet other) {
    return new Condition<>(actual -> actual.isSubset(other), "subset of %s", other);
  }
}
