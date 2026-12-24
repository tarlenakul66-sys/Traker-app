package com.example

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.example.ui.components.EditableValueChip
import com.example.ui.components.editableTagForLabel
import com.example.ui.components.inferEditableNumericMeta
import com.example.ui.components.parseEditableNumber
import com.example.ui.components.resolveEditableValue
import com.example.util.InrFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EditableSliderValueTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `inferEditableNumericMeta detects INR amount, years, percentage, and tariff`() {
        val amountMeta = inferEditableNumericMeta("₹5,00,000", 500000.0, 25000.0..10000000.0)
        assertEquals("₹", amountMeta.prefix)
        assertEquals("", amountMeta.suffix)
        assertFalse(amountMeta.allowDecimal)
        assertEquals("500000", amountMeta.initialText)
        assertEquals("₹25,000", amountMeta.minDisplay)
        assertEquals("₹1,00,00,000", amountMeta.maxDisplay)

        val yearsMeta = inferEditableNumericMeta("5 yrs", 5.0, 1.0..30.0)
        assertEquals("", yearsMeta.prefix)
        assertEquals(" yrs", yearsMeta.suffix)
        assertFalse(yearsMeta.allowDecimal)
        assertEquals("5", yearsMeta.initialText)
        assertEquals("1 yrs", yearsMeta.minDisplay)
        assertEquals("30 yrs", yearsMeta.maxDisplay)

        val pctMeta = inferEditableNumericMeta("10.0%", 10.0, 0.0..18.0)
        assertEquals("", pctMeta.prefix)
        assertEquals("%", pctMeta.suffix)
        assertTrue(pctMeta.allowDecimal)
        assertEquals("10", pctMeta.initialText)

        val tariffMeta = inferEditableNumericMeta("₹8.0/unit", 8.0, 3.0..20.0)
        assertEquals("₹", tariffMeta.prefix)
        assertEquals("/unit", tariffMeta.suffix)
        assertTrue(tariffMeta.allowDecimal)
        assertEquals("8", tariffMeta.initialText)
    }

    @Test
    fun `parseEditableNumber strips formatting and rejects invalid inputs`() {
        assertEquals(500000.0, parseEditableNumber("₹5,00,000")!!, 0.001)
        assertEquals(12.5, parseEditableNumber("12.5%")!!, 0.001)
        assertEquals(7.0, parseEditableNumber(" 7 ")!!, 0.001)
        assertNull(parseEditableNumber(""))
        assertNull(parseEditableNumber("abc"))
        assertNull(parseEditableNumber("."))
    }

    @Test
    fun `resolveEditableValue rounds integers and clamps to range`() {
        assertEquals(30.0, resolveEditableValue(45.0, 1.0..30.0, allowDecimal = false), 0.001)
        assertEquals(1.0, resolveEditableValue(0.0, 1.0..30.0, allowDecimal = false), 0.001)
        assertEquals(6.0, resolveEditableValue(5.7, 1.0..30.0, allowDecimal = false), 0.001)
        assertEquals(12.5, resolveEditableValue(12.5, 4.0..24.0, allowDecimal = true), 0.001)
        assertEquals(24.0, resolveEditableValue(30.0, 4.0..24.0, allowDecimal = true), 0.001)
    }

    @Test
    fun `clicking amount, years, and percentage updates values immediately`() {
        var amount by mutableDoubleStateOf(500000.0)
        var years by mutableDoubleStateOf(5.0)
        var rate by mutableDoubleStateOf(10.0)

        composeTestRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column {
                    EditableValueChip(
                        label = "Target Goal",
                        valueText = InrFormatter.format(amount),
                        value = amount,
                        range = 25000.0..10000000.0,
                        textStyle = MaterialTheme.typography.titleSmall,
                        onConfirmValue = { amount = it }
                    )
                    EditableValueChip(
                        label = "Time Horizon",
                        valueText = "${years.toInt()} yrs",
                        value = years,
                        range = 1.0..30.0,
                        textStyle = MaterialTheme.typography.titleSmall,
                        onConfirmValue = { years = it }
                    )
                    EditableValueChip(
                        label = "Interest Rate",
                        valueText = "${InrFormatter.formatDecimal(rate)}%",
                        value = rate,
                        range = 0.0..18.0,
                        textStyle = MaterialTheme.typography.titleSmall,
                        onConfirmValue = { rate = it }
                    )
                }
            }
        }

        // Edit Amount: ₹5,00,000 -> ₹7,50,000
        composeTestRule.onNodeWithTag(editableTagForLabel("Target Goal")).performClick()
        composeTestRule.onNodeWithTag("editable_value_input").performTextReplacement("750000")
        composeTestRule.onNodeWithTag("editable_value_confirm").performClick()
        assertEquals(750000.0, amount, 0.001)
        composeTestRule.onNodeWithText("₹7,50,000").assertIsDisplayed()

        // Edit Years: 5 yrs -> 12 yrs
        composeTestRule.onNodeWithTag(editableTagForLabel("Time Horizon")).performClick()
        composeTestRule.onNodeWithTag("editable_value_input").performTextReplacement("12")
        composeTestRule.onNodeWithTag("editable_value_confirm").performClick()
        assertEquals(12.0, years, 0.001)
        composeTestRule.onNodeWithText("12 yrs").assertIsDisplayed()

        // Edit Percentage: 10.0% -> 14.5%
        composeTestRule.onNodeWithTag(editableTagForLabel("Interest Rate")).performClick()
        composeTestRule.onNodeWithTag("editable_value_input").performTextReplacement("14.5")
        composeTestRule.onNodeWithTag("editable_value_confirm").performClick()
        assertEquals(14.5, rate, 0.001)
        composeTestRule.onNodeWithText("14.5%").assertIsDisplayed()
    }
}
