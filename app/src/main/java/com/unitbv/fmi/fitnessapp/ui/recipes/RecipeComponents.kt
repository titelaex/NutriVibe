package com.unitbv.fmi.fitnessapp.ui.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.unitbv.fmi.fitnessapp.models.Recipe
import com.unitbv.fmi.fitnessapp.models.RecipeCategory
import com.unitbv.fmi.fitnessapp.ui.common.ValidatedTextField
import com.unitbv.fmi.fitnessapp.ui.theme.nutriColors

@Composable
fun RecipeCard(recipe: Recipe, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(recipe.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${recipe.prepTime} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                CaloriesBadge(recipe.calories)
                if (recipe.isOwn) {
                    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(4.dp)) {
                        Text("Rețeta ta", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
            if (recipe.instructions.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(recipe.instructions, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(12.dp))
            MacroBar(recipe)
        }
    }
}

@Composable
fun CaloriesBadge(calories: Int) {
    Surface(color = MaterialTheme.nutriColors.caloriesContainer, shape = RoundedCornerShape(16.dp)) {
        Text(
            "$calories kcal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

/** Bara proportionala proteine / carbohidrati / grasimi + etichete. */
@Composable
fun MacroBar(recipe: Recipe) {
    val c = MaterialTheme.nutriColors
    val total = (recipe.protein + recipe.carbs + recipe.fats).toFloat()
    if (total > 0f) {
        Row(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))) {
            if (recipe.protein > 0) Box(Modifier.weight(recipe.protein / total).fillMaxHeight().background(c.protein))
            if (recipe.carbs > 0) Box(Modifier.weight(recipe.carbs / total).fillMaxHeight().background(c.carbs))
            if (recipe.fats > 0) Box(Modifier.weight(recipe.fats / total).fillMaxHeight().background(c.fats))
        }
        Spacer(Modifier.height(8.dp))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        MacroPill("P: ${recipe.protein}g", c.proteinContainer, c.protein)
        MacroPill("C: ${recipe.carbs}g", c.carbsContainer, c.carbs)
        MacroPill("G: ${recipe.fats}g", c.fatsContainer, c.fats)
    }
}

@Composable
fun MacroPill(text: String, background: Color, content: Color) {
    Surface(color = background, shape = RoundedCornerShape(8.dp)) {
        Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = content, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

@Composable
fun RecipeFormDialog(
    form: RecipeForm,
    onChange: ((RecipeForm) -> RecipeForm) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (form.editingId == null) "Publică o rețetă" else "Editează rețeta") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ValidatedTextField(form.name, { v -> onChange { it.copy(name = v) } }, "Nume rețetă", form.errors["name"], Modifier.fillMaxWidth())
                Text("Categorie", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                RecipeCategory.all.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { cat ->
                            FilterChip(selected = form.category == cat, onClick = { onChange { it.copy(category = cat) } }, label = { Text(cat) }, modifier = Modifier.weight(1f))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValidatedTextField(form.calories, { v -> onChange { it.copy(calories = v) } }, "Calorii", form.errors["calories"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    ValidatedTextField(form.prepTime, { v -> onChange { it.copy(prepTime = v) } }, "Minute", form.errors["prepTime"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValidatedTextField(form.protein, { v -> onChange { it.copy(protein = v) } }, "Prot.", form.errors["protein"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    ValidatedTextField(form.carbs, { v -> onChange { it.copy(carbs = v) } }, "Carb.", form.errors["carbs"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    ValidatedTextField(form.fats, { v -> onChange { it.copy(fats = v) } }, "Grăs.", form.errors["fats"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                }
                ValidatedTextField(form.ingredients, { v -> onChange { it.copy(ingredients = v) } }, "Ingrediente (unul pe linie)", null, Modifier.fillMaxWidth(), singleLine = false, imeAction = ImeAction.Default)
                ValidatedTextField(form.instructions, { v -> onChange { it.copy(instructions = v) } }, "Mod de preparare", null, Modifier.fillMaxWidth(), singleLine = false, imeAction = ImeAction.Default)
            }
        },
        confirmButton = { Button(onClick = onSave) { Text("Salvează") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } }
    )
}

