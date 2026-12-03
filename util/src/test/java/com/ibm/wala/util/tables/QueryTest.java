package com.ibm.wala.util.tables;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;

class QueryTest {

  private static StringTable tableWithMissingCells() {
    StringTable table = new StringTable(new String[] {"key", "optional"});
    table.addRow(Map.of("key", "other", "optional", "present"));
    table.addRow(Map.of("key", "match"));
    return table;
  }

  private static StringTable tableWithMissingKey() {
    StringTable table = tableWithMissingCells();
    table.addRow(Map.of("optional", "unkeyed"));
    return table;
  }

  @Test
  void equalitySelectionPreservesMissingCells() {
    assertThat(Query.selectStarWhereEquals(tableWithMissingCells(), "key", "match"))
        .singleElement()
        .satisfies(
            row -> assertThat(row).containsOnly(entry("key", "match"), entry("optional", null)));
  }

  @Test
  void equalitySelectionSkipsMissingFilterCells() {
    assertThat(Query.selectStarWhereEquals(tableWithMissingCells(), "optional", "present"))
        .containsExactly(Map.of("key", "other", "optional", "present"));
  }

  @Test
  void comparingToNullDoesNotSelectMissingFilterCells() {
    assertThat(Query.selectStarWhereEquals(tableWithMissingCells(), "optional", null)).isEmpty();
  }

  @Test
  void equalitySelectionWithUnknownColumnReturnsNoRows() {
    assertThat(Query.selectStarWhereEquals(tableWithMissingCells(), "unknown", "present"))
        .isEmpty();
  }

  @Test
  void projectionIncludesNullForMissingAttribute() {
    assertThat(Query.selectWhereEquals(tableWithMissingKey(), "optional", "key", "match"))
        .containsExactly((String) null);
  }

  @Test
  void predicateCanSelectMissingCell() {
    assertThat(Query.selectStarWhere(tableWithMissingCells(), "optional", Objects::isNull))
        .singleElement()
        .satisfies(
            row -> assertThat(row).containsOnly(entry("key", "match"), entry("optional", null)));
  }

  @Test
  void tableViewPreservesMissingCells() {
    Table<String> source = tableWithMissingKey();

    Table<String> view = Query.viewWhereEquals(source, "key", "match");

    assertThat(view.getNumberOfRows()).isEqualTo(1);
    assertThat(view.row2Map(0)).containsOnly(entry("key", "match"), entry("optional", null));
  }

  @Test
  void stringTableViewPreservesMissingCells() {
    StringTable view = Query.viewWhereEquals(tableWithMissingKey(), "key", "match");

    assertThat(view.getNumberOfRows()).isEqualTo(1);
    assertThat(view.row2Map(0)).containsOnly(entry("key", "match"), entry("optional", null));
  }
}
