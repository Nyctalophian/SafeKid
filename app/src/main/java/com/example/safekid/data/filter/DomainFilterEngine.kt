package com.example.safekid.data.filter

enum class DomainStatus {
    ALLOWED,
    BLOCKED,
    REVIEW
}

data class DomainFilterResult(
    val domain: String,
    val status: DomainStatus,
    val reason: String,
    val matchedRule: String? = null
)

object DomainFilterEngine {

    val defaultAllowedDomains: Set<String> = setOf(
        "google.com",
        "wikipedia.org",
        "khanacademy.org",
        "youtube.com"
    )

    val defaultBlockedDomains: Set<String> = setOf(
        "example-malware.com",
        "fake-casino.com",
        "phishing-test.com"
    )

    private val suspiciousKeywords: List<String> = listOf(
        "phishing",
        "malware",
        "casino",
        "gambling",
        "porn",
        "adult",
        "judi",
        "togel",
        "bokep",
        "xxx"
    )

    private val ipv4Regex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

    fun evaluate(
        domainInput: String,
        customBlockedDomains: Set<String> = emptySet(),
        customAllowedDomains: Set<String> = emptySet()
    ): DomainFilterResult {
        val cleaned = cleanHost(domainInput)

        if (cleaned.isBlank()) {
            return DomainFilterResult(
                domain = domainInput.trim(),
                status = DomainStatus.REVIEW,
                reason = "Domain belum diisi atau formatnya tidak valid."
            )
        }

        if (ipv4Regex.matches(cleaned)) {
            return DomainFilterResult(
                domain = cleaned,
                status = DomainStatus.REVIEW,
                reason = "Alamat IP langsung tidak dapat dinilai dan perlu ditinjau orang tua."
            )
        }

        if (!isValidDomain(cleaned)) {
            return DomainFilterResult(
                domain = cleaned,
                status = DomainStatus.REVIEW,
                reason = "Format domain tidak valid dan perlu diperiksa."
            )
        }

        val domain = cleaned

        findMatchingRule(domain, defaultBlockedDomains + normalizeRules(customBlockedDomains))
            ?.let { rule ->
                return DomainFilterResult(
                    domain = domain,
                    status = DomainStatus.BLOCKED,
                    reason = "Domain cocok dengan aturan blokir ($rule).",
                    matchedRule = rule
                )
            }

        findMatchingRule(domain, defaultAllowedDomains + normalizeRules(customAllowedDomains))
            ?.let { rule ->
                return DomainFilterResult(
                    domain = domain,
                    status = DomainStatus.ALLOWED,
                    reason = "Domain cocok dengan aturan izin ($rule).",
                    matchedRule = rule
                )
            }

        suspiciousKeywords.firstOrNull { domain.contains(it) }?.let { keyword ->
            return DomainFilterResult(
                domain = domain,
                status = DomainStatus.REVIEW,
                reason = "Domain mengandung kata kunci mencurigakan \"$keyword\" dan perlu ditinjau.",
                matchedRule = keyword
            )
        }

        return DomainFilterResult(
            domain = domain,
            status = DomainStatus.REVIEW,
            reason = "Domain belum terdaftar dalam aturan dan perlu ditinjau orang tua."
        )
    }


    fun normalize(input: String): String? {
        val cleaned = cleanHost(input)
        return cleaned.takeIf { it.isNotBlank() && !ipv4Regex.matches(it) && isValidDomain(it) }
    }

    private fun cleanHost(input: String): String {
        var host = input.trim().lowercase()

        // Buang skema apa pun (http://, https://, ftp://, dst.) dan "//" di depan.
        if (host.contains("://")) host = host.substringAfter("://")
        host = host.removePrefix("//")

        // Buang path, query, fragment.
        host = host.substringBefore("/").substringBefore("?").substringBefore("#")

        // Buang user:pass@ dan port.
        host = host.substringAfterLast("@").substringBefore(":")

        return host.trimEnd('.').removePrefix("www.")
    }

    private fun isValidDomain(domain: String): Boolean {
        if (domain.isBlank() || domain.length > 253) return false

        val labels = domain.split(".")
        if (labels.size < 2) return false

        val labelsOk = labels.all { label ->
            label.isNotEmpty() &&
                    label.length <= 63 &&
                    label.first().isLetterOrDigit() &&
                    label.last().isLetterOrDigit() &&
                    label.all { it.isLetterOrDigit() || it == '-' }
        }

        val tld = labels.last()
        return labelsOk && tld.length >= 2 && !tld.all { it.isDigit() }
    }

    private fun normalizeRules(rules: Set<String>): Set<String> =
        rules.mapNotNull { normalize(it) }.toSet()

    private fun findMatchingRule(domain: String, rules: Set<String>): String? =
        rules.firstOrNull { rule -> domain == rule || domain.endsWith(".$rule") }
}