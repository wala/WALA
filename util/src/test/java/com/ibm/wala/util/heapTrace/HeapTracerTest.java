package com.ibm.wala.util.heapTrace;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.lang.reflect.Field;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class HeapTracerTest {
  private record Root(@Nullable Object[] references, byte[] smallArray) {}

  private static final class Leaf {}

  @Test
  void tracesNestedArraysAndCountsSharedReferencesOnce() throws Exception {
    Leaf leaf = new Leaf();
    Root root =
        new Root(new Object[] {null, new Object[] {new long[2000], leaf}, leaf}, new byte[1]);
    Field references = Root.class.getDeclaredField("references");
    Field smallArray = Root.class.getDeclaredField("smallArray");

    HeapTracer.Result result = new HeapTracer(List.of(root), false).perform();

    assertSoftly(softly -> {
      softly.assertThat(result.getTotalSize()).isEqualTo(16081);
      softly
          .assertThat(result.toString())
          .contains("Total instances: 5", "Total size(bytes): 16081", "Totals: 4 16068")
          .contains(" root: " + references)
          .doesNotContain(" root: " + smallArray);
    });
  }
}
