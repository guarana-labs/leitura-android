package br.guaranalabs.leitura_android.core.data.local

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "pages",
    primaryKeys = ["bookId", "pageNumber"],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class PageEntity(
    val bookId: String,
    /** 1-based. */
    val pageNumber: Int,
    val paragraphs: List<String>,
    val wordCount: Int,
)

/** Just what the index needs, without loading the text of every page. */
data class PageSummaryRow(
    val pageNumber: Int,
    val wordCount: Int,
)
