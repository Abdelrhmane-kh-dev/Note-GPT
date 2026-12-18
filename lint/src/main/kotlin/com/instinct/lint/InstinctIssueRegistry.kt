package com.instinct.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API
import com.android.tools.lint.detector.api.Issue

class InstinctIssueRegistry : IssueRegistry() {
    override val issues: List<Issue> = listOf(DesignSystemDetector.ISSUE)
    override val api: Int = CURRENT_API
    override val vendor: Vendor = Vendor(
        vendorName = "Instinct Factory",
        identifier = "com.instinct.lint",
        feedbackUrl = "https://github.com/Dr-Abdelrhmane-Khalefa/instinct-android-factory/issues"
    )
}
