package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiSugarAnalyzer
import com.example.api.SugarScanResult
import com.example.data.AppDatabase
import com.example.data.ScanEntity
import com.example.data.ScanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ScanUiState {
    object Idle : ScanUiState
    object Loading : ScanUiState
    data class Success(val result: SugarScanResult, val scanId: Long) : ScanUiState
    data class Error(val message: String) : ScanUiState
}

class SugarViewModel(
    application: Application,
    private val repository: ScanRepository
) : AndroidViewModel(application) {

    private val TAG = "SugarViewModel"

    // Scan History loaded reactively from Room
    val scanHistory: StateFlow<List<ScanEntity>> = repository.allScans
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current screen scan execution state
    private val _scanUiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanUiState: StateFlow<ScanUiState> = _scanUiState.asStateFlow()

    // Mock mode toggle (useful for demonstrating real Gemini vs local mock database)
    private val _forceMock = MutableStateFlow(!GeminiSugarAnalyzer.isApiKeyConfigured())
    val forceMock: StateFlow<Boolean> = _forceMock.asStateFlow()

    // Selected scan result to view in detail screen
    private val _selectedScanId = MutableStateFlow<Int?>(null)
    val selectedScanId: StateFlow<Int?> = _selectedScanId.asStateFlow()

    fun setForceMock(enabled: Boolean) {
        _forceMock.value = enabled
    }

    fun selectScan(id: Int?) {
        _selectedScanId.value = id
    }

    fun resetScanState() {
        _scanUiState.value = ScanUiState.Idle
    }

    /**
     * Executes the analysis for any of the scan modes.
     */
    fun performScan(
        scanType: String, // "BARCODE", "NUTRITION_LABEL", "INGREDIENTS", "CAMERA"
        inputText: String? = null,
        bitmap: Bitmap? = null
    ) {
        viewModelScope.launch {
            _scanUiState.value = ScanUiState.Loading

            try {
                Log.d(TAG, "Starting scan type: $scanType, payload text: $inputText, payload bitmap: ${bitmap != null}")
                val result = GeminiSugarAnalyzer.analyzeFood(
                    scanType = scanType,
                    inputText = inputText,
                    bitmap = bitmap,
                    forceMock = _forceMock.value
                )

                // Persist successful results locally in Room History
                val scanId = repository.insert(
                    ScanEntity(
                        foodName = result.foodName,
                        scanType = scanType,
                        sugarGrams = result.totalSugarGrams,
                        addedSugarGrams = result.addedSugarGrams,
                        sugarLevel = result.sugarLevel,
                        healthRating = result.healthRating,
                        confidenceScore = result.confidenceScore,
                        hiddenSugarsFound = result.hiddenSugarsFound.joinToString(","),
                        explanation = result.explanation,
                        portionSize = result.portionSize,
                        isMockResult = !GeminiSugarAnalyzer.isApiKeyConfigured() || _forceMock.value
                    )
                )

                _scanUiState.value = ScanUiState.Success(result, scanId)
            } catch (e: Exception) {
                Log.e(TAG, "Analysis failed: ${e.message}", e)
                _scanUiState.value = ScanUiState.Error(e.message ?: "Analysis failed. Please check connection and try again.")
            }
        }
    }

    // Deletes a single scan by ID
    fun deleteScan(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    // Clears entire scan history
    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    // Factory Provider
    class Factory(
        private val application: Application,
        private val repository: ScanRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SugarViewModel::class.java)) {
                return SugarViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
