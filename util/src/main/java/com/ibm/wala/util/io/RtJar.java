package com.ibm.wala.util.io;

import com.ibm.wala.util.PlatformUtil;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.jar.JarFile;
import org.jspecify.annotations.Nullable;

/** Utility class to find the file holding the classes for the core Java standard library. */
public class RtJar {

  private RtJar() {}

  /**
   * Returns the file holding the classes for the core Java standard library from the provided jar
   * files. The file may be a jar file or a jmod file.
   *
   * @param x an iterator over jar files
   * @return the file holding the classes for the core Java standard library, or null if not found
   */
  public static @Nullable JarFile getRtJar(Iterator<JarFile> x) {
    while (x.hasNext()) {
      JarFile jar = x.next();
      if (isRuntimeJar(jar.getName())) {
        return jar;
      }
    }

    return null;
  }

  private static boolean isRuntimeJar(String path) {
    Path fileName = Path.of(path).getFileName();
    if (fileName == null) {
      return false;
    }
    return switch (fileName.toString()) {
      case "core.jar", "java.base.jmod", "rt.jar" -> true;
      case "classes.jar" -> PlatformUtil.onMacOSX();
      default -> false;
    };
  }

  /**
   * Prints the path of the first runtime jar in the {@code sun.boot.class.path} property to
   * standard error, if present.
   *
   * @throws RuntimeException if an I/O error occurs while opening or closing a jar
   */
  public static void main(String[] args) {
    String bootClassPath = System.getProperty("sun.boot.class.path");
    if (bootClassPath == null) {
      return;
    }

    for (String entry : bootClassPath.split(File.pathSeparator)) {
      if (!entry.endsWith(".jar")) {
        continue;
      }
      try (JarFile jar = new JarFile(entry)) {
        if (isRuntimeJar(jar.getName())) {
          System.err.println(jar.getName());
          return;
        }
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
  }
}
