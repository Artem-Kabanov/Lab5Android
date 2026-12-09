package com.example.charactercatalog.data

import android.content.Context
import androidx.room.*
import com.example.charactercatalog.domain.Character
import com.example.charactercatalog.domain.CharacterFilters
import kotlinx.coroutines.flow.*

class FilterPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("filters", Context.MODE_PRIVATE)
    fun read() = CharacterFilters(prefs.getString("name", "").orEmpty(), prefs.getString("status", "").orEmpty(), prefs.getString("gender", "").orEmpty())
    fun save(value: CharacterFilters) {
        prefs.edit().putString("name", value.name).putString("status", value.status).putString("gender", value.gender).apply()
    }
}
class FilterBadgeCache {
    private val _active = MutableStateFlow(false)
    val active = _active.asStateFlow()
    fun update(filters: CharacterFilters) { _active.value = filters.active }
}
@Entity(tableName = "favorites")
data class FavoriteEntity(@PrimaryKey val id: Int, val name: String, val status: String, val species: String, val gender: String, val origin: String, val location: String, val episodes: Int, val description: String, val emoji: String) {
    fun toCharacter() = Character(id, name, status, species, gender, origin, location, episodes, description, emoji)
    companion object {
        fun from(c: Character) = FavoriteEntity(c.id, c.name, c.status, c.species, c.gender, c.origin, c.location, c.episodes, c.description, c.emoji)
    }
}
@Dao
abstract class FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY name") abstract fun observeAll(): Flow<List<FavoriteEntity>>
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)") abstract suspend fun exists(id: Int): Boolean
    @Insert(onConflict = OnConflictStrategy.REPLACE) abstract suspend fun insert(entity: FavoriteEntity)
    @Query("DELETE FROM favorites WHERE id = :id") abstract suspend fun delete(id: Int)
    @Transaction open suspend fun toggle(entity: FavoriteEntity) {
        if (exists(entity.id)) delete(entity.id) else insert(entity)
    }
}
@Database(entities = [FavoriteEntity::class], version = 1, exportSchema = false)
abstract class CatalogDatabase : RoomDatabase() { abstract fun favorites(): FavoriteDao }
