package com.ibm.wala.util.intset;

import static com.ibm.wala.util.intset.IntSetAssert.assertThat;
import static com.ibm.wala.util.intset.IntSetConditions.sameValueAs;
import static com.ibm.wala.util.intset.IntSetConditions.size;
import static com.ibm.wala.util.intset.IntSetConditions.subsetOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MutableSharedBitVectorIntSetTest {

  @Test
  void equalSharedRangesHaveTheSameValue() {
    var set = sharedRange(40_000, 40_032);
    var other = sharedRange(40_000, 40_032);

    assertThat(set).is(sameValueAs(other));
  }

  @Test
  void privateOnlySetIsSubsetOfLargerPrivateOnlySet() {
    var set = new MutableSharedBitVectorIntSet(SparseIntSet.singleton(7));
    var other = new MutableSharedBitVectorIntSet(SparseIntSet.pair(7, 13));

    assertThat(set).is(subsetOf(other));
  }

  @Test
  void subsetOfSharedRangeIncludesPrivateValue() {
    var subset = sharedRange(10_000, 10_032);
    subset.add(10_039);
    var superset = sharedRange(10_000, 10_040);

    assertThat(subset).is(subsetOf(superset));
  }

  @Test
  void subsetOfSharedRangeRejectsMissingPrivateValue() {
    var set = sharedRange(20_000, 20_032);
    set.add(20_040);
    var other = sharedRange(20_000, 20_040);

    assertThat(set).isNot(subsetOf(other));
  }

  @Test
  void subsetOfSharedRangeRejectsMissingSharedValue() {
    var set = sharedRange(30_000, 30_032);
    set.add(30_039);
    var other = sharedRange(30_001, 30_041);

    assertThat(set).isNot(subsetOf(other));
  }

  @Test
  void addsValuesFromSetWithoutSharedPart() {
    var set = new MutableSharedBitVectorIntSet(SparseIntSet.pair(7, 13));
    var other = new MutableSharedBitVectorIntSet(SparseIntSet.pair(13, 17));

    assertThat(set.addAll(other)).as("union adds 17").isTrue();
    assertThat(set).has(size(3)).containsExactly(7, 13, 17);
  }

  private static MutableSharedBitVectorIntSet sharedRange(int start, int end) {
    var bits = new BitVectorIntSet();
    IntStream.range(start, end).forEach(bits::add);
    return new MutableSharedBitVectorIntSet(bits);
  }
}
