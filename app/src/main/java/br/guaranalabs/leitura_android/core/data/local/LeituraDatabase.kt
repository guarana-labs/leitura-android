package br.guaranalabs.leitura_android.core.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [BookEntity::class, PageEntity::class, PageImageEntity::class, WordEntity::class, HighlightEntity::class],
    version = 4,
    exportSchema = true,
    autoMigrations = [
        // 2: images inside pages (a new table; books imported before simply have none).
        AutoMigration(from = 1, to = 2),
        // 3: the user's words (a new table).
        AutoMigration(from = 2, to = 3),
        // 4: highlighted passages (a new table).
        AutoMigration(from = 3, to = 4),
    ],
)
@TypeConverters(Converters::class)
abstract class LeituraDatabase : RoomDatabase() {
    abstract val bookDao: BookDao
    abstract val wordDao: WordDao
    abstract val highlightDao: HighlightDao

    companion object {
        const val NAME = "leitura.db"
    }
}
