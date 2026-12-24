package io.github.prateekthakur272.tagyard.domain.rules

/** Numeric core plus optional pre-release suffix. Build metadata (`+5`) is ignored. */
data class Version(
    val major: Long,
    val minor: Long,
    val patch: Long,
    val pre: String = "",
) : Comparable<Version> {

    override fun compareTo(other: Version): Int =
        compareValuesBy(this, other, Version::major, Version::minor, Version::patch)
            .takeIf { it != 0 } ?: comparePre(pre, other.pre)

    companion object {
        private val pattern =
            Regex("""(\d+)(?:\.(\d+))?(?:\.(\d+))?(?:-([0-9A-Za-z.-]+))?""")
        private val preReleaseWords = Regex("^(alpha|beta|rc|pre|preview|dev|snapshot)", RegexOption.IGNORE_CASE)

        /** Parses `v1.2.3`, `1.2`, `release-2.0.1`; null when there is no number. */
        fun parse(text: String?): Version? {
            val m = pattern.find(text ?: return null) ?: return null
            fun part(i: Int) = m.groupValues[i].toLongOrNull() ?: 0L
            // Suffixes such as "-release" or "-arm64" are flavours, not pre-releases.
            val suffix = m.groupValues[4].takeIf { preReleaseWords.containsMatchIn(it) }.orEmpty()
            return Version(part(1), part(2), part(3), suffix)
        }

        private fun comparePre(a: String, b: String): Int {
            if (a == b) return 0
            if (a.isEmpty()) return 1 // stable > pre-release
            if (b.isEmpty()) return -1
            val x = a.split('.')
            val y = b.split('.')
            for (i in 0 until maxOf(x.size, y.size)) {
                val l = x.getOrNull(i) ?: return -1
                val r = y.getOrNull(i) ?: return 1
                val ln = l.toLongOrNull()
                val rn = r.toLongOrNull()
                val c = when {
                    ln != null && rn != null -> ln.compareTo(rn)
                    ln != null -> -1
                    rn != null -> 1
                    else -> l.compareTo(r)
                }
                if (c != 0) return c
            }
            return 0
        }
    }
}
