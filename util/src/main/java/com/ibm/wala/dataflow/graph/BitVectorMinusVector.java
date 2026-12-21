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
package com.ibm.wala.dataflow.graph;

import static com.google.common.base.Preconditions.checkArgument;

import com.ibm.wala.fixpoint.BitVectorVariable;
import com.ibm.wala.fixpoint.UnaryOperator;
import com.ibm.wala.util.intset.BitVector;
import com.ibm.wala.util.intset.BitVectorIntSet;
import com.ibm.wala.util.intset.IntSet;
import org.jspecify.annotations.Nullable;

/** Operator OUT = IN / v */
public class BitVectorMinusVector extends UnaryOperator<BitVectorVariable> {

  private final BitVectorIntSet v;

  public BitVectorMinusVector(BitVector v) {
    this.v = new BitVectorIntSet(v);
  }

  // UnaryOperator allows a null lhs for side effects. This override requires a destination.
  @Override
  public byte evaluate(@SuppressWarnings("NullAway") BitVectorVariable lhs, BitVectorVariable rhs)
      throws IllegalArgumentException {

    checkArgument(lhs != null, "lhs == null");
    checkArgument(rhs != null, "rhs == null");
    IntSet rhsValue = rhs.getValue();
    checkArgument(rhsValue != null, "S == null");
    BitVectorVariable U = new BitVectorVariable();
    BitVectorIntSet bv = new BitVectorIntSet();
    bv.addAll(rhsValue);
    bv.removeAll(v);
    U.addAll(bv.getBitVector());
    if (!lhs.sameValue(U)) {
      lhs.copyState(U);
      return CHANGED;
    } else {
      return NOT_CHANGED;
    }
  }

  @Override
  public String toString() {
    return "U " + v;
  }

  @Override
  public int hashCode() {
    return 9901 * v.hashCode();
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o instanceof BitVectorMinusVector other) {
      return v.sameValue(other.v);
    } else {
      return false;
    }
  }
}
