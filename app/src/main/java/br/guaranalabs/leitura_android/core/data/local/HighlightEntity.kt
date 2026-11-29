package br.guaranalabs.leitura_android.core.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A passage the user highlighted, anchored to where it is in the book. Pages never change after
 * import, so page + paragraph + character offsets keep pointing at the same words.
 */
@Entity(
    tableName = "highlights",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("bookId")],
)
data class HighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: String,
    /** 1-based, like [PageEntity.pageNumber]. */
    val pageNumber: Int,
    /** Index into the page's paragraphs (images don't count). */
    val paragraphIndex: Int,
    /** Character offsets in the paragraph: [start, end). */
    val start: Int,
    val end: Int,
    /** The passage itself, so lists don't need to load the page. */
    val text: String,
    val createdAt: Long,
)
