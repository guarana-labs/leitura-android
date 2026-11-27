package br.guaranalabs.leitura_android.core.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/** An image on a page, shown before paragraph number [before] (like the website's `pages.images`). */
@Entity(
    tableName = "page_images",
    primaryKeys = ["bookId", "pageNumber", "position"],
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
data class PageImageEntity(
    val bookId: String,
    val pageNumber: Int,
    /** Order of the image on its page. */
    val position: Int,
    /** Relative to the app's files folder ("books/<id>/images/1.webp"). */
    val path: String,
    val alt: String?,
    val width: Int?,
    val height: Int?,
    val before: Int,
)
