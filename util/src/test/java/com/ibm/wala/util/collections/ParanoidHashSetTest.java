package com.ibm.wala.util.collections;

import static org.assertj.core.api.Assertions.assertThat;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class ParanoidHashSetTest {

  @Test
  void keepsOneNullElementInInsertionOrder() {
    ParanoidHashSet<@Nullable String> set = new ParanoidHashSet<>();
    set.add(null);
    set.add("value");
    set.add(null);

    assertThat(set).containsExactly(null, "value");
  }
}
