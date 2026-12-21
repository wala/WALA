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

/** Operator OUT = IN - filterSet */
public class BitVectorFilter extends UnaryOperator<BitVectorVariable> {

  private final BitVectorIntSet mask;

  public BitVectorFilter(BitVector mask) {
    checkArgument(mask != null, "null mask");
    this.mask = new BitVectorIntSet(mask);
  }

  // UnaryOperator allows a null lhs for side effects. This override requires a destination.
  @Override
  public byte evaluate(@SuppressWarnings("NullAway") BitVectorVariable lhs, BitVectorVariable rhs)
      throws IllegalArgumentException {
    checkArgument(rhs != null, "rhs == null");
    checkArgument(lhs != null, "null other");
    BitVectorVariable U = new BitVectorVariable();
    U.copyState(lhs);

    IntSet r = rhs.getValue();
    if (r == null) {
      return NOT_CHANGED;
    }

    BitVectorIntSet rr = new BitVectorIntSet();
    rr.addAll(r);
    rr.removeAll(mask);

    System.err.println("adding " + rr + " to " + lhs);

    U.addAll(rr.getBitVector());

    if (!lhs.sameValue(U)) {
      lhs.copyState(U);
      return CHANGED;
    } else {
      return NOT_CHANGED;
    }
  }

  @Override
  public String toString() {
    return "U - " + mask;
  }

  @Override
  public int hashCode() {
    return 29 * mask.hashCode();
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o instanceof BitVectorFilter other) {
      return mask.equals(other.mask);
    } else {
      return false;
    }
  }
}
