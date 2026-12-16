package com.ibm.wala.util.intset;

import static com.ibm.wala.util.intset.IntSetConditions.disjointFrom;
import static com.ibm.wala.util.intset.IntSetConditions.overlaps;
import static com.ibm.wala.util.intset.IntSetConditions.subsetOf;
import static com.ibm.wala.util.intset.PrimitiveIteratorAssertions.assertExhausted;
import static com.ibm.wala.util.intset.SparseIntSetAssert.assertThat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class SparseIntSetTest {

  @Test
  void mutableCopyConstructorRejectsNullSource() {
    assertThatIllegalArgumentException().isThrownBy(() -> new MutableSparseIntSet((IntSet) null));
  }

  @Test
  void makeRejectsNullSource() {
    assertThatIllegalArgumentException().isThrownBy(() -> MutableSparseIntSet.make(null));
  }

  @Test
  void copySetRejectsNullSource() {
    var set = MutableSparseIntSet.makeEmpty();

    assertThatIllegalArgumentException().isThrownBy(() -> set.copySet(null));
  }

  @Test
  void addAllRejectsNullSparseSet() {
    var set = MutableSparseIntSet.makeEmpty();

    assertThatIllegalArgumentException().isThrownBy(() -> set.addAll(null));
  }

  @Test
  void isSubsetRejectsNullOperand() {
    var set = new SparseIntSet();

    assertThatIllegalArgumentException().isThrownBy(() -> set.isSubset(null));
  }

  @Test
  void copyingMutableSetOntoItselfPreservesValues() {
    MutableSparseIntSet set = MutableSparseIntSet.make(SparseIntSet.pair(7, 13));

    set.copySet(set);

    assertThat(set).containsExactly(7, 13);
  }

  @Test
  void copiesBitVectorValuesIntoSparseSets() {
    IntSet source = new BitVectorIntSet(SparseIntSet.pair(7, 13));

    var sparse = new SparseIntSet(source);
    var mutable = MutableSparseIntSet.make(source);

    assertThat(sparse).as("sparse copy").containsExactly(7, 13);
    assertThat(mutable).as("mutable sparse copy").containsExactly(7, 13);
  }

  @Test
  void addingBetweenValuesPreservesSortedOrder() {
    var set = SparseIntSet.pair(7, 13);

    assertThat(SparseIntSet.add(set, 9)).containsExactly(7, 9, 13);
  }

  @Test
  void addingAnExistingValuePreservesSetContents() {
    var set = SparseIntSet.pair(7, 13);

    assertThat(SparseIntSet.add(set, 7)).containsExactly(7, 13);
  }

  @Test
  void addingAfterLastValueIgnoresSpareCapacity() {
    var set = MutableSparseIntSet.makeEmpty();
    set.add(7);

    assertThat(SparseIntSet.add(set, 13)).containsExactly(7, 13);
  }

  @Test
  void addingToClearedSetIgnoresRetainedValues() {
    var set = MutableSparseIntSet.make(SparseIntSet.pair(7, 13));
    set.clear();

    assertThat(SparseIntSet.add(set, 17)).containsExactly(17);
  }

  @Test
  void emptySetVisitsNoValues() {
    var visited = new ArrayList<Integer>();

    new SparseIntSet().foreach(visited::add);

    assertThat(visited).isEmpty();
  }

  @Test
  void emptySetHasNoValuesAfterExclusion() {
    var visited = new ArrayList<Integer>();

    new SparseIntSet().foreachExcluding(SparseIntSet.singleton(7), visited::add);

    assertThat(visited).isEmpty();
  }

  @Test
  void foreachExcludingVisitsValuesOutsideFilter() {
    var visited = new ArrayList<Integer>();

    SparseIntSet.pair(7, 13).foreachExcluding(SparseIntSet.singleton(7), visited::add);

    assertThat(visited).containsExactly(13);
  }

  @Test
  void emptySetIsSubsetOfBitVector() {
    var empty = new SparseIntSet();
    var bitVector = new BitVectorIntSet(SparseIntSet.singleton(7));

    assertThat(empty).as("subset of %s", bitVector).is(subsetOf(bitVector));
  }

  @Test
  void emptySetHasNoOverlapWithBitVector() {
    var empty = new SparseIntSet();
    var bitVector = new BitVectorIntSet(SparseIntSet.singleton(7));

    assertThat(empty).as("overlap with %s", bitVector).is(disjointFrom(bitVector));
  }

  @Test
  void populatedSparseSetOverlapsBitVectorWithCommonValue() {
    var set = SparseIntSet.pair(7, 13);
    var bitVector = new BitVectorIntSet(SparseIntSet.singleton(13));

    assertThat(set).as("overlap of %s and %s", set, bitVector).is(overlaps(bitVector));
  }

  @Test
  void sparseSetsHaveNoOverlapWhenEitherIsEmpty() {
    var empty = new SparseIntSet();
    var populated = SparseIntSet.singleton(7);

    assertThat(empty).as("empty receiver").is(disjointFrom(populated));
    assertThat(populated).as("empty operand").is(disjointFrom(empty));
  }

  @Test
  void populatedSparseSetsOverlapWhenTheyShareAValue() {
    var left = SparseIntSet.pair(7, 13);
    var right = SparseIntSet.pair(9, 13);

    assertThat(left).as("overlap of %s and %s", left, right).is(overlaps(right));
  }

  @Test
  void intersectingSingletonWithSupersetKeepsItsValue() {
    var set = MutableSparseIntSet.make(SparseIntSet.singleton(7));

    set.intersectWith(SparseIntSet.pair(7, 13));

    assertThat(set).containsExactly(7);
  }

  @Test
  void intersectingSingletonWithDisjointSetEmptiesReceiver() {
    var set = MutableSparseIntSet.make(SparseIntSet.singleton(7));

    set.intersectWith(SparseIntSet.pair(9, 13));

    assertThat(set).isEmpty();
  }

  @Test
  void intersectingLargerSetWithIncludedSingletonKeepsCommonValue() {
    var set = new MutableSparseIntSetFactory().make(new int[] {7, 9, 11, 13, 17});

    set.intersectWith(SparseIntSet.singleton(13));

    assertThat(set).containsExactly(13);
  }

  @Test
  void intersectingWithAbsentSingletonEmptiesReceiver() {
    var set = MutableSparseIntSet.make(SparseIntSet.pair(7, 13));

    set.intersectWith(SparseIntSet.singleton(9));

    assertThat(set).isEmpty();
  }

  @Test
  void removingBitVectorValuesFromEmptyMutableSetKeepsItEmpty() {
    var set = MutableSparseIntSet.makeEmpty();

    set.removeAll(new BitVectorIntSet(SparseIntSet.singleton(7)));

    assertThat(set).isEmpty();
  }

  @Test
  void removingRawBitVectorValuesFromEmptyMutableSetKeepsItEmpty() {
    var set = MutableSparseIntSet.makeEmpty();
    var filter = new BitVector();
    filter.set(7);

    set.removeAll(filter);

    assertThat(set).isEmpty();
  }

  @Test
  void emptyIteratorThrowsOnExhaustion() {
    assertExhausted(new SparseIntSet().intIterator());
  }

  @Test
  void iteratorThrowsAfterLastElement() {
    IntIterator iterator = SparseIntSet.singleton(7).intIterator();

    assertThat(iterator.next()).isEqualTo(7);
    assertExhausted(iterator);
  }

  @Test
  void iteratorStopsBeforeUnusedCapacity() {
    MutableSparseIntSet set = MutableSparseIntSet.makeEmpty();
    set.add(7);
    IntIterator iterator = set.intIterator();

    assertThat(iterator.next()).isEqualTo(7);
    assertExhausted(iterator);
  }

  @Test
  void ordinalSetIteratorPropagatesExhaustionException() {
    OrdinalSet<String> set =
        new OrdinalSet<>(SparseIntSet.singleton(0), new MutableMapping<>(new String[] {"value"}));
    Iterator<String> iterator = set.iterator();

    assertThat(iterator.next()).isEqualTo("value");
    assertSoftly(softly -> {
      softly.assertThat(iterator).isExhausted();
      softly.assertThatThrownBy(iterator::next).isInstanceOf(NoSuchElementException.class);
    });
  }
}
