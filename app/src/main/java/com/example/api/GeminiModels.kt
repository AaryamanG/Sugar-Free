package com.example.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// Request representation for Gemini REST API
@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null,
    val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class InlineData(
    val mimeType: String,
    val data: String // Base64 encoded string
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null,
    val responseSchema: ResponseSchema? = null
)

@JsonClass(generateAdapter = true)
data class ResponseSchema(
    val type: String,
    val properties: Map<String, SchemaProperty>? = null,
    val required: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class SchemaProperty(
    val type: String,
    val description: String? = null,
    val items: SchemaItems? = null
)

@JsonClass(generateAdapter = true)
data class SchemaItems(
    val type: String
)

// Response representation from Gemini REST API
@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

// The actual output schema we expect from Gemini for our food/sugar scan
@JsonClass(generateAdapter = true)
data class SugarScanResult(
    @Json(name = "foodName") val foodName: String,
    @Json(name = "portionSize") val portionSize: String,
    @Json(name = "totalSugarGrams") val totalSugarGrams: Double?,
    @Json(name = "addedSugarGrams") val addedSugarGrams: Double?,
    @Json(name = "sugarLevel") val sugarLevel: String, // "LOW", "MEDIUM", "HIGH", "VERY_HIGH"
    @Json(name = "healthRating") val healthRating: String, // "HEALTHY", "MODERATE", "UNHEALTHY"
    @Json(name = "confidenceScore") val confidenceScore: Double?,
    @Json(name = "hiddenSugarsFound") val hiddenSugarsFound: List<String>,
    @Json(name = "explanation") val explanation: String
)
