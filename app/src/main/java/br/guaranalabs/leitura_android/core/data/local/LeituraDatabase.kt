package br.guaranalabs.leitura_android.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [BookEntity::class, PageEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class LeituraDatabase : RoomDatabase() {
    abstract val bookDao: BookDao

    companion object {
        const val NAME = "leitura.db"
    }
}
