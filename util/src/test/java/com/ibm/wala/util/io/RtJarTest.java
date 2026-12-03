package com.ibm.wala.util.io;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated("Command tests temporarily replace System.err and change sun.boot.class.path")
class RtJarTest {

  private static final String BOOT_CLASS_PATH = "sun.boot.class.path";

  @TempDir Path tempDir;

  @Test
  void skipsJarNamedForFileSystemRoot() throws IOException {
    Path otherJar = writeJar("other.jar");
    String root = otherJar.toAbsolutePath().getRoot().toString();
    try (JarFile rootNamedJar =
            new JarFile(otherJar.toFile()) {
              @Override
              public String getName() {
                return root;
              }
            };
        JarFile runtimeJar = new JarFile(writeJar("java.base.jmod").toFile());
        JarFile found = RtJar.getRtJar(List.of(rootNamedJar, runtimeJar).iterator())) {
      assertThat(found).isSameAs(runtimeJar);
    }
  }

  @Test
  void returnsNullForEmptyIterator() throws IOException {
    try (JarFile found = RtJar.getRtJar(Collections.emptyIterator())) {
      assertThat(found).isNull();
    }
  }

  @Test
  void returnsNullWhenNoRuntimeJarMatches() throws IOException {
    try (JarFile otherJar = new JarFile(writeJar("other.jar").toFile());
        JarFile found = RtJar.getRtJar(List.of(otherJar).iterator())) {
      assertThat(found).isNull();
    }
  }

  @Test
  void recognizesClassesJarOnlyOnMacOS() throws IOException {
    try (JarFile classesJar = new JarFile(writeJar("classes.jar").toFile());
        JarFile found = RtJar.getRtJar(List.of(classesJar).iterator())) {
      assertThat(found).isSameAs(OS.MAC.isCurrentOs() ? classesJar : null);
    }
  }

  @Test
  void printsNothingWhenBootClassPathIsAbsent() {
    assertThat(runMainWithBootClassPath(null)).isEmpty();
  }

  @Test
  void printsNothingWhenBootClassPathIsEmpty() {
    assertThat(runMainWithBootClassPath("")).isEmpty();
  }

  @Test
  void printsNothingWhenBootClassPathContainsOnlyUnrelatedJars() throws IOException {
    assertThat(runMain(writeJar("other.jar"))).isEmpty();
  }

  @Test
  void printsFirstRuntimeJarOnBootClassPath() throws IOException {
    Path nonJar = tempDir.resolve("not-a-jar.txt");
    Path otherJar = writeJar("other.jar");
    Path runtimeJar = writeJar("core.jar");
    Path laterRuntimeJar = writeJar("rt.jar");

    assertThat(runMain(nonJar, otherJar, runtimeJar, laterRuntimeJar))
        .isEqualTo(runtimeJar + System.lineSeparator());
  }

  @Test
  void printsRtJarOnBootClassPath() throws IOException {
    Path runtimeJar = writeJar("rt.jar");
    assertThat(runMain(runtimeJar)).isEqualTo(runtimeJar + System.lineSeparator());
  }

  @Test
  void reportsFailureToOpenJarOnBootClassPath() {
    Path missingJar = tempDir.resolve("missing.jar");
    assertThatThrownBy(() -> runMain(missingJar))
        .isInstanceOf(RuntimeException.class)
        .hasCauseInstanceOf(IOException.class);
  }

  private Path writeJar(String name) throws IOException {
    Path path = tempDir.resolve(name);
    try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(path))) {
      out.finish();
    }
    return path;
  }

  private static String runMain(Path... entries) {
    return runMainWithBootClassPath(
        Arrays.stream(entries).map(Path::toString).collect(Collectors.joining(File.pathSeparator)));
  }

  private static String runMainWithBootClassPath(@Nullable String bootClassPath) {
    String previousBootClassPath = System.getProperty(BOOT_CLASS_PATH);
    PrintStream previousErr = System.err;
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    try (PrintStream err = new PrintStream(output, false, StandardCharsets.UTF_8)) {
      System.setErr(err);
      setBootClassPath(bootClassPath);
      RtJar.main(new String[0]);
    } finally {
      System.setErr(previousErr);
      setBootClassPath(previousBootClassPath);
    }
    return output.toString(StandardCharsets.UTF_8);
  }

  private static void setBootClassPath(@Nullable String bootClassPath) {
    if (bootClassPath == null) {
      System.clearProperty(BOOT_CLASS_PATH);
    } else {
      System.setProperty(BOOT_CLASS_PATH, bootClassPath);
    }
  }
}
