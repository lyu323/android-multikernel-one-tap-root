#!/usr/bin/env python3
"""Embed src/core/handoff/handoff.sh as a C/C++ string literal.

The upstream tree relies on an out-of-tree generator; this is the in-tree
replacement so a plain `./gradlew :app:assembleDebug` works on a clean clone.
"""
import sys


def main() -> None:
    src, dst = sys.argv[1], sys.argv[2]
    data = open(src, "rb").read()
    lines = ["/* Generated from core/handoff/handoff.sh - do not edit. */",
             "static const char kHandoffScript[] ="]
    for line in data.splitlines(keepends=True):
        text = line.decode("utf-8")
        escaped = (text.replace("\\", "\\\\")
                       .replace('"', '\\"')
                       .replace("\n", "\\n")
                       .replace("\r", "\\r")
                       .replace("\t", "\\t"))
        lines.append('  "%s"' % escaped)
    lines.append("  ;")
    lines.append("")
    open(dst, "w").write("\n".join(lines))


if __name__ == "__main__":
    main()
