package com.ibm.wala.gradle

import com.diffplug.spotless.ConfigurationCacheHackList
import com.diffplug.spotless.FormatterFunc
import com.diffplug.spotless.FormatterStep
import com.diffplug.spotless.Lint
import com.diffplug.spotless.SerializedFunction
import java.io.File
import java.io.Serial
import java.io.Serializable

/**
 * Wraps a Spotless [FormatterStep] so that any leading YAML front-matter block (`--- ... ---`) is
 * hidden from [FormatterStep.lint], with reported lint line numbers shifted back to match the
 * original file.
 *
 * [`com.appmattus.markdownlint` configures Flexmark without YAML front-matter
 * support](https://github.com/appmattus/markdown-lint/issues/59), so a leading `--- ... ---` block
 * is parsed as a horizontal rule and a setext H2 heading. Spotless's built-in `toggleOffOnRegex` is
 * not sufficient because it still passes the full text to the linter and only hides overlapping
 * lints, which still distorts document-wide heading rules (such as `SingleH1Rule` checking whether
 * the first H1 has a preceding node).
 *
 * Keeping the delegate's [FormatterStep.getName] preserves `suppressLintsFor` filters that match
 * against the underlying step name. Once upstream issue #59 is resolved and adopted, this wrapper
 * can be removed.
 */
fun FormatterStep.skipYamlFrontMatter(): FormatterStep =
    FormatterStep.create(
        name,
        StepState(this, optimizeForEquality = false),
        ToEqualityState(),
        ToFormatterFunc(),
    )

/**
 * Serializable holder for the wrapped [FormatterStep] that delegates Spotless's split between
 * configuration-cache roundtripping (preserving machine-specific state such as project root paths)
 * and remote-build-cache equality (omitting them) via [ConfigurationCacheHackList].
 */
private class StepState(
    delegate: FormatterStep,
    optimizeForEquality: Boolean,
) : Serializable {

  private val steps =
      (if (optimizeForEquality) ConfigurationCacheHackList.forEquality()
          else ConfigurationCacheHackList.forRoundtrip())
          .apply { addAll(listOf(delegate)) }

  fun delegate(): FormatterStep = steps.steps.single()

  private companion object {
    @Serial private const val serialVersionUID = 1L
  }
}

// Explicit SerializedFunction classes ensure deterministic Java serialization for Gradle's
// configuration cache; Kotlin SAM lambdas are not reliably Serializable.
private class ToEqualityState : SerializedFunction<StepState, StepState> {

  override fun apply(state: StepState) = StepState(state.delegate(), optimizeForEquality = true)

  private companion object {
    @Serial private const val serialVersionUID = 1L
  }
}

private class ToFormatterFunc : SerializedFunction<StepState, FormatterFunc> {

  override fun apply(state: StepState): FormatterFunc =
      YamlFrontMatterSkippingFunc(state.delegate())

  private companion object {
    @Serial private const val serialVersionUID = 1L
  }
}

private class YamlFrontMatterSkippingFunc(
    private val delegate: FormatterStep,
) : FormatterFunc.NeedsFile, FormatterFunc.Closeable {

  // Formatting must keep the original file intact rather than deleting the YAML prologue; `null`
  // from `delegate.format` signals no change, which `applyWithFile` represents by returning `unix`.
  override fun applyWithFile(unix: String, file: File): String = delegate.format(unix, file) ?: unix

  override fun lint(content: String, file: File): List<Lint> {
    val match =
        YAML_FRONT_MATTER_REGEX.find(content) ?: return delegate.lint(content, file).orEmpty()
    val prefix = match.value
    val lineOffset = prefix.count { it == '\n' }
    val body = content.substring(prefix.length)
    val lints = delegate.lint(body, file) ?: return emptyList()
    return lints.map { lint ->
      if (lint.lineStart == Lint.LINE_UNDEFINED) {
        // File-level sentinel (-1); shifting it would produce a bogus positive line number.
        lint
      } else if (lint.lineEnd > lint.lineStart) {
        Lint.atLineRange(
            lint.lineStart + lineOffset,
            lint.lineEnd + lineOffset,
            lint.shortCode,
            lint.detail,
        )
      } else {
        Lint.atLine(lint.lineStart + lineOffset, lint.shortCode, lint.detail)
      }
    }
  }

  override fun close() {
    delegate.close()
  }

  private companion object {
    // Anchor at `\A` so mid-document horizontal rules or setext headings are not matched, and
    // consume at most one blank separator line after closing `---`: `FirstLineH1Rule` requires the
    // title immediately after that single blank line to appear on line 1, while extra blank lines
    // still surface as lint errors.
    private val YAML_FRONT_MATTER_REGEX =
        Regex("""\A---\r?\n(?:[^\n]*\n)*?---(?:\r?\n(?:\r?\n)?|\z)""")
  }
}
