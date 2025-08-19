package mfa.ai.trend_hairstyles.data.remote

data class RequestModel(
    val contents: List<ContentRequest>,
    val generationConfig: GenerationConfigRequest,
)

data class ContentRequest(
    val parts: List<PartRequest>,
)

data class PartRequest(
    val text: String?,
    val inline_data: InlineDataRequest?,
)

data class InlineDataRequest(
    val mime_type: String,
    val data: String,
)

data class GenerationConfigRequest(
    val responseModalities: List<String>,
)
