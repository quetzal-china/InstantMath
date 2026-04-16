package com.instantmath.text

object TextNormalizer {
    fun normalize(input: String): String {
        if (input.isBlank()) return input

        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '，' -> sb.append(',')
                '。' -> sb.append('.')
                '（' -> sb.append('(')
                '）' -> sb.append(')')
                '【' -> sb.append('[')
                '】' -> sb.append(']')
                '｛' -> sb.append('{')
                '｝' -> sb.append('}')
                '：' -> sb.append(':')
                '；' -> sb.append(';')
                '！' -> sb.append('!')
                '？' -> sb.append('?')
                '＝' -> sb.append('=')
                '＋' -> sb.append('+')
                '－' -> sb.append('-')
                '×' -> sb.append('*')
                '÷' -> sb.append('/')
                '≤' -> sb.append("<=")
                '≥' -> sb.append(">=")
                '≠' -> sb.append("!=")
                '　' -> sb.append(' ')
                else -> {
                    if (ch.code in 0xFF01..0xFF5E) {
                        sb.append((ch.code - 0xFEE0).toChar())
                    } else {
                        sb.append(ch)
                    }
                }
            }
        }

        return postProcess(sb.toString())
    }

    private fun postProcess(s: String): String {
        return s.replace(Regex("\\s+"), " ").trim()
    }
}
