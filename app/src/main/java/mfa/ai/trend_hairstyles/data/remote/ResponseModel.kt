package mfa.ai.trend_hairstyles.data.remote

data class ResponseModel(
    val candidates: List<Candidate>?,
    val content: Content?,
    val usageMetadata: UsageMetadata,
    val modelVersion: String,
    val responseId: String,
)

data class Candidate(
    val content: Content,
    val finishReason: String,
    val index: Long,
)

data class Content(
    val parts: List<Part>,
    val role: String,
)

data class Part(
    val text: String?,
    val inlineData: InlineData?,
)

data class InlineData(
    val mimeType: String,
    val data: String,
)

data class UsageMetadata(
    val promptTokenCount: Long,
    val candidatesTokenCount: Long,
    val totalTokenCount: Long,
    val promptTokensDetails: List<PromptTokensDetail>,
    val candidatesTokensDetails: List<CandidatesTokensDetail>,
)

data class PromptTokensDetail(
    val modality: String,
    val tokenCount: Long,
)

data class CandidatesTokensDetail(
    val modality: String,
    val tokenCount: Long,
)
