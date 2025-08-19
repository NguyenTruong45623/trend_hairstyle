package mfa.ai.trend_hairstyles.ui.model

class Hairstyle : ArrayList<HairstyleItem>()

data class HairstyleItem(
    val category: String,
    val description: String,
    val gender: List<String>,
    val image: String,
    val name: String,
    val tags: List<String>
)