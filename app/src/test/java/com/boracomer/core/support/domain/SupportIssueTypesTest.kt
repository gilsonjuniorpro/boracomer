package com.boracomer.core.support.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SupportIssueTypesTest {

    @Test
    fun presets_includeAllIssueTypes() {
        assertThat(SupportIssueTypes.presets).containsExactlyElementsIn(SupportIssueType.entries)
    }
}
