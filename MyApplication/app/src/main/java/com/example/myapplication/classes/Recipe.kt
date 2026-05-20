import androidx.annotation.DrawableRes

data class Recipe(
    @DrawableRes val image: Int,
    val title: String,
    val category: String,
    val cookingTime: String,
    val energy: String,
    val rating: Float,
    val description: String,
    val reviews: Int,
    val ingredients: List<Ingredient>
)
