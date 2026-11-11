package com.wifind.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Reports flow state (UI_SPEC §5.4–5.6): the chosen spot and the purpose
 * ratings/details travel from the location step to the rate step and are
 * cleared when the flow completes. Scoped to the nested `reports_flow`
 * graph entry in NavGraph, so the state survives step transitions and back
 * navigation but not a finished report.
 *
 * Step 6 adds the auto-read device snapshot and speed result; step 7 adds
 * `submit()` (UI_SPEC §10 build order).
 */
class ReportViewModel : ViewModel() {

    /** Everything the flow collects before a report can be built. */
    data class Form(
        val selectedSpot: Spot? = null,
        /** purpose -> stars (1..5); a missing entry means "not rated yet". */
        val ratings: Map<Purpose, Int> = emptyMap(),
        /** Optional notes, capped at [MAX_DETAILS] characters (mockup page 7). */
        val details: String = "",
    )

    private val _form = MutableStateFlow(Form())
    val form: StateFlow<Form> = _form

    fun selectSpot(spot: Spot?) {
        _form.update { it.copy(selectedSpot = spot) }
    }

    /** Stores [stars] for [purpose], clamped to 1..5 (0 is never stored). */
    fun setRating(purpose: Purpose, stars: Int) {
        _form.update { form ->
            form.copy(ratings = form.ratings + (purpose to stars.coerceIn(1, 5)))
        }
    }

    /** Notes text, truncated to the field's counter limit. */
    fun setDetails(text: String) {
        _form.update { it.copy(details = text.take(MAX_DETAILS)) }
    }

    /** Clears everything so the next report starts fresh (confirm -> Home). */
    fun reset() {
        _form.value = Form()
    }

    companion object {
        /** "0/200" cap shown under the details field (mockup page 7). */
        const val MAX_DETAILS = 200
    }
}
