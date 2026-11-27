package br.guaranalabs.leitura_android.core.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [BookEntity::class, PageEntity::class, PageImageEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [
        // 2: images inside pages (a new table; books imported before simply have none).
        AutoMigration(from = 1, to = 2),
    ],
)
@TypeConverters(Converters::class)
abstract class LeituraDatabase : RoomDatabase() {
    abstract val bookDao: BookDao

    companion object {
        const val NAME = "leitura.db"
    }
}
