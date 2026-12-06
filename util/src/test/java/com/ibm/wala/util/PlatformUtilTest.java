package com.ibm.wala.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.module.ModuleFinder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.api.util.ClearSystemProperty;
import org.junit.jupiter.api.util.SetSystemProperty;

@Isolated("Changes the java.version and os.name system properties")
class PlatformUtilTest {

  @Test
  @SetSystemProperty(key = "os.name", value = "LINUX")
  void matchesLinuxIgnoringCase() {
    assertThat(PlatformUtil.onLinux()).as("onLinux() for LINUX").isTrue();
  }

  @Test
  @SetSystemProperty(key = "os.name", value = "Windows 11")
  void matchesWindowsWithReleaseInName() {
    assertThat(PlatformUtil.onWindows()).as("onWindows() for Windows 11").isTrue();
  }

  @Test
  @ClearSystemProperty(key = "java.version")
  void reportsRuntimeVersionWithoutVersionProperty() {
    assertThat(PlatformUtil.getJavaRuntimeVersion()).isEqualTo(Runtime.version().feature());
  }

  @Test
  void listsOnlyJavaBaseWhenRequested() {
    assertThat(PlatformUtil.getJDKModuleNames(true)).containsExactly("java.base");
  }

  @Test
  void listsEveryModuleInTheRuntimeImage() {
    var moduleNames =
        ModuleFinder.ofSystem().findAll().stream()
            .map(module -> module.descriptor().name())
            .toList();

    assertThat(PlatformUtil.getJDKModuleNames(false))
        .containsExactlyInAnyOrderElementsOf(moduleNames);
  }
}
