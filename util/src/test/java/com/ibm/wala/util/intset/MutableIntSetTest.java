/*
 * Copyright (c) 2002 - 2006 IBM Corporation.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *     IBM Corporation - initial API and implementation
 */
package com.ibm.wala.util.intset;

import static com.ibm.wala.util.intset.IntSetAssert.assertThat;
import static com.ibm.wala.util.intset.IntSetConditions.sameValueAs;
import static com.ibm.wala.util.intset.IntSetConditions.subsetOf;
import static com.ibm.wala.util.intset.IntSetUtil.diff;

import java.util.List;
import org.junit.jupiter.api.Test;

class MutableIntSetTest {

  private static void doMutableIntSet(MutableIntSetFactory<?> factory) {
    MutableIntSet v = factory.parse("{9,17}");
    MutableIntSet w = factory.make(new int[] {});
    MutableIntSet x = factory.make(new int[] {7, 4, 2, 4, 2, 2});
    MutableIntSet y = factory.make(new int[] {7, 7, 7, 2, 7, 1});
    MutableIntSet z = factory.parse("{ 9 }");

    System.err.println(w); // { }
    System.err.println(x); // { 2 4 7 }
    System.err.println(y); // { 1 2 7 }
    System.err.println(z); // { 9 }

    MutableIntSet temp = factory.makeCopy(x);
    temp.intersectWith(y);
    System.err.println(temp); // { 2 7 }
    temp.copySet(x);
    temp.addAll(y);
    System.err.println(temp); // { 1 2 4 7 }
    temp.copySet(x);
    System.err.println(IntSetUtil.diff(x, y, factory)); // { 4 }
    System.err.println(IntSetUtil.diff(v, z, factory)); // { 17 }
    System.err.println(IntSetUtil.diff(z, v, factory)); // { }

    // assertThat(x.union(z).intersection(y.union(z)).equals(x.intersection(y).union(z))).isTrue();
    MutableIntSet temp1 = factory.makeCopy(x);
    MutableIntSet temp2 = factory.makeCopy(x);
    MutableIntSet tempY = factory.makeCopy(y);
    temp1.addAll(z);
    tempY.addAll(z);
    temp1.intersectWith(tempY);
    temp2.intersectWith(y);
    temp2.addAll(z);
    assertThat(temp1).is(sameValueAs(temp2));

    // assertThat(x.union(z).diff(z).equals(x)).isTrue();
    assertThat(w).isEmpty();
    assertThat(diff(x, x, factory)).isEmpty();
    assertThat(diff(z, v, factory)).isEmpty();
    assertThat(diff(v, z, factory)).is(sameValueAs(SparseIntSet.singleton(17)));
    assertThat(diff(z, v, factory)).isEmpty();
    assertThat(z).is(subsetOf(v));
    temp = factory.make();
    temp.add(4);
    System.err.println(temp); // { 4 }
    temp.add(7);
    System.err.println(temp); // { 4 7 }
    temp.add(2);
    System.err.println(temp); // { 2 4 7 }
    System.err.println(x); // { 2 4 7 }
    assertThat(temp).is(sameValueAs(x));

    MutableIntSet a =
        factory.parse(
            "{1,3,5,7,9,11,13,15,17,19,21,23,25,27,29,31,33,35,37,39,41,43,45,47,49,51,53,55,57,59}");
    System.err.println(a); // { 1 3 5 7 9 11 13 15 17 19 21 23 25 27 29 31 33
    // 35
    // 37 39 41 43 45 47 49 51 53 55 57 59 }
    assertThat(a).is(sameValueAs(a));
    IntSet i = a.intersection(temp);
    assertThat(i).is(sameValueAs(SparseIntSet.singleton(7)));
    a.add(100);
    assertThat(a).is(sameValueAs(a));

    MutableIntSet b =
        factory.parse(
            "{1,3,5,7,9,11,13,15,17,19,21,23,25,27,29,31,33,35,37,39,41,43,45,47,49,51,53,55,57,59,100}");
    assertThat(a).is(sameValueAs(b)).is(subsetOf(b));

    IntSet f = IntSetUtil.diff(b, factory.parse("{7,8,9}"), factory);
    System.err.println(f);
    assertThat(f).toCollection().doesNotContain(7, 8, 9);
    assertThat(f).isNot(sameValueAs(b)).is(subsetOf(b));

    IntSet tmp =
        factory.parse(
            "{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50,51,53,55,57,59,61,63}");
    f = IntSetUtil.diff(b, tmp, factory);
    System.err.println(f);
    assertThat(f)
        .isNot(sameValueAs(b))
        .is(subsetOf(b))
        .toCollection()
        .doesNotContainAnyElementsOf(List.of(51, 53, 55, 57, 59))
        .contains(100);

    tmp =
        factory.parse(
            "{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50,51,53,55,57,59,61,63,100}");
    f = IntSetUtil.diff(b, tmp, factory);
    System.err.println(f);
    assertThat(f)
        .isNot(sameValueAs(b))
        .is(subsetOf(b))
        .toCollection()
        .doesNotContain(51, 53, 55, 57, 59, 100);

    b = factory.makeCopy(a);
    assertThat(a).is(sameValueAs(b));
    b.remove(1);
    b.add(0);
    assertThat(a).isNot(sameValueAs(b));

    a = factory.parse("{1}");
    assertThat(a).isNot(subsetOf(b));
    b.remove(0);
    assertThat(a).isNot(subsetOf(b));
    a.remove(1);
    assertThat(a).isEmpty();
    a.intersection(temp);
    assertThat(a).isEmpty();

    temp2 = factory.make();
    assertThat(temp2).is(sameValueAs(a));

    a =
        factory.parse(
            "{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50,51,53,55,57,59,61,63}");
    b =
        factory.parse(
            "{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50,52,54,56,58,60,62}");
    MutableIntSet c =
        factory.parse("{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50}");
    MutableIntSet d =
        factory.parse("{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50}");
    MutableIntSet e = factory.parse("{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34}");

    assertThat(e).is(subsetOf(d));
    e.addAll(d);
    assertThat(e).is(subsetOf(d));
    e.remove(12);
    assertThat(e).is(subsetOf(d));
    e.add(105);
    assertThat(e).isNot(subsetOf(d));

    assertThat(b).isNot(subsetOf(a));

    b.add(53);
    assertThat(b).isNot(subsetOf(a));

    a.add(52);
    a.remove(52);
    assertThat(b).isNot(subsetOf(a));

    c.add(55);
    assertThat(c).isNot(subsetOf(b));

    d.add(53);
    assertThat(d).is(subsetOf(b));

    d = factory.make();
    d.copySet(c);
    assertThat(d).isNot(subsetOf(b));

    a = factory.parse("{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50}");
    b = factory.parse("{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48}");
    assertThat(a).isNot(sameValueAs(b));
    b.add(50);
    assertThat(a).is(sameValueAs(b));
    a.add(11);
    b.add(11);
    assertThat(a).is(sameValueAs(b));

    a = factory.parse("{2,4,6,8,10,12,14,16,18,20,50}");
    b = factory.parse("{24,26,28,30,32,34,36,38,40,42,44,46,48}");
    c = factory.parse("{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50}");
    a.addAll(b);
    a.add(22);
    assertThat(a).is(sameValueAs(c));

    a = factory.parse("{2,4,6,8,10,12,14,16,18,20,50}");
    b = factory.parse("{24,26,28,30,32,34,36,38,40,42,44,46,48}");
    c = factory.parse("{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50}");
    b.addAll(factory.parse("{22}"));
    a.addAll(b);
    assertThat(a).is(sameValueAs(c));

    a = factory.parse("{2,4,6,8,10,12,14,16,18,20}");
    b = factory.parse("{22,24,26,28,30,32,34,36,38,40,42,44,46,48}");
    c = factory.parse("{2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,32,34,36,38,40,42,44,46,48,50}");
    c.remove(22);
    a.addAll(b);
    assertThat(a).isNot(sameValueAs(c));

    a =
        factory.parse(
            "{1,3,5,7,9,11,13,15,17,19,21,23,25,27,29,31,33,35,37,39,41,43,45,47,49,51,53,55,57,59}");
    System.err.println(a); // { 1 3 5 7 9 11 13 15 17 19 21 23 25 27 29 31 33
    // 35
    // 37 39 41 43 45 47 49 51 53 55 57 59 }
    assertThat(a).is(sameValueAs(a));
    i = a.intersection(temp);
    assertThat(i).is(sameValueAs(SparseIntSet.singleton(7)));
    a.add(100);
    assertThat(a).is(sameValueAs(a));

    b =
        factory.parse(
            "{1,3,5,7,9,11,13,15,17,19,21,23,25,27,29,31,33,35,37,39,41,43,45,47,49,51,53,55,57,59,100}");
    assertThat(a).is(sameValueAs(b)).is(subsetOf(b));

    b = factory.makeCopy(a);
    assertThat(a).is(sameValueAs(b));
    b.remove(1);
    b.add(0);
    assertThat(a).isNot(sameValueAs(b));

    a.clear();
    assertThat(a).isEmpty();

    a = factory.parse("{1}");
    assertThat(a).isNot(subsetOf(b));
    b.remove(0);
    assertThat(a).isNot(subsetOf(b));
    a.remove(1);
    assertThat(a).isEmpty();
    a.intersection(temp);
    assertThat(a).isEmpty();

    temp2 = factory.make();
    assertThat(temp2).is(sameValueAs(a));

    for (int idx = 500; idx < 550; ) {
      for (int xx = 0; xx < 50; xx++, idx++) {
        temp2.add(idx);
      }
      System.err.println(temp2);
    }

    for (int idx = 3000; idx < 3200; ) {
      for (int xx = 0; xx < 50; xx++, idx++) {
        temp2.add(idx);
      }
      System.err.println(temp2);
    }

    temp2.clear();
    assertThat(temp2).isEmpty();

    temp2 = factory.make();
    assertThat(temp2).is(sameValueAs(a));

    for (int idx = 500; idx < 550; ) {
      for (int xx = 0; xx < 50; xx++, idx++) {
        temp2.add(idx);
      }
      System.err.println(temp2);
    }

    for (int idx = 0; idx < 25; idx++) {
      temp2.add(idx);
      System.err.println(temp2);
    }

    temp2.clear();
    assertThat(temp2).isEmpty();
  }

  /** Test the MutableSharedBitVectorIntSet implementation */
  @Test
  public void testMutableSharedBitVectorIntSet() {
    doMutableIntSet(new MutableSharedBitVectorIntSetFactory());
  }

  /** Test the MutableSparseIntSet implementation */
  @Test
  public void testMutableSparseIntSet() {
    doMutableIntSet(new MutableSparseIntSetFactory());
  }

  @Test
  public void testBimodalMutableSparseIntSet() {
    doMutableIntSet(new BimodalMutableIntSetFactory());
  }

  /** Test the BitVectorIntSet implementation */
  @Test
  public void testBitVectorIntSet() {
    doMutableIntSet(new BitVectorIntSetFactory());
  }

  /** Test the SemiSparseMutableIntSet implementation */
  @Test
  public void testSemiSparseMutableIntSet() {
    doMutableIntSet(new SemiSparseMutableIntSetFactory());
  }
}
