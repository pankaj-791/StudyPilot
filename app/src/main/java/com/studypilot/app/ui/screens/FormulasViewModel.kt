package com.studypilot.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studypilot.app.data.Formula
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.data.Subject
import com.studypilot.app.domain.FormulaFilter
import com.studypilot.app.domain.StarterFormulas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FormulasViewModel(app: Application) : AndroidViewModel(app) {
    private val db = StudyPilotDatabase.get(app)
    private val dao = db.formulaDao()
    private val all = dao.observeAll()

    val subjects: StateFlow<List<Subject>> = db.subjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val hasAny: StateFlow<Boolean> = all.map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query
    private val _subjectFilter = MutableStateFlow<Long?>(null)
    val subjectFilter: StateFlow<Long?> = _subjectFilter
    private val _favoritesOnly = MutableStateFlow(false)
    val favoritesOnly: StateFlow<Boolean> = _favoritesOnly

    val formulas: StateFlow<List<Formula>?> = combine(all, _query, _subjectFilter, _favoritesOnly) { list, q, subject, favorites ->
        list.filter { f ->
            (!favorites || f.isFavorite) &&
                (subject == null || f.subjectId == subject) &&
                FormulaFilter.matches(f.name, f.expression, f.notes, q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    fun clearError() { _error.value = null }

    fun setQuery(value: String) { _query.value = value }
    fun setSubjectFilter(id: Long?) { _subjectFilter.value = id }
    fun setFavoritesOnly(value: Boolean) { _favoritesOnly.value = value }
    fun clearFilters() {
        _subjectFilter.value = null
        _favoritesOnly.value = false
    }

    private fun run(message: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                _error.value = "$message: ${e.message ?: "unknown error"}"
            }
        }
    }

    fun save(existing: Formula?, subjectId: Long?, name: String, expression: String, notes: String) = run("Could not save the formula") {
        if (existing == null) {
            dao.insert(Formula(subjectId = subjectId, name = name.trim(), expression = expression.trim(), notes = notes.trim(), createdAt = System.currentTimeMillis()))
        } else {
            dao.update(existing.copy(subjectId = subjectId, name = name.trim(), expression = expression.trim(), notes = notes.trim()))
        }
    }

    fun toggleFavorite(formula: Formula) = run("Could not update the formula") {
        dao.update(formula.copy(isFavorite = !formula.isFavorite))
    }

    fun delete(formula: Formula) = run("Could not delete the formula") {
        dao.delete(formula)
    }

    fun addStarter() = run("Could not add the starter formulas") {
        val now = System.currentTimeMillis()
        dao.insertAll(StarterFormulas.all.map { Formula(subjectId = null, name = it.name, expression = it.expression, notes = it.notes, createdAt = now) })
    }
}
