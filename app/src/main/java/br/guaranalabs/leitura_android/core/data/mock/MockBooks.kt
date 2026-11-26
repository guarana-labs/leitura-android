package br.guaranalabs.leitura_android.core.data.mock

import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.PageSummary
import br.guaranalabs.leitura_android.core.domain.util.countWords

/**
 * Sample library used by previews and by [MockBookRepository] until books are stored with Room.
 * All texts are in the public domain.
 */
object MockBooks {

    private const val HOUR = 60 * 60 * 1000L
    private const val DAY = 24 * HOUR

    // Fixed, so previews always look the same.
    private const val NOW = 1_795_000_000_000L

    val portugueseParagraphs = listOf(
        "Uma noite destas, vindo da cidade para o Engenho Novo, encontrei no trem da Central um rapaz aqui do bairro, que eu conheço de vista e de chapéu. Cumprimentou-me, sentou-se ao pé de mim, falou da lua e dos ministros, e acabou recitando-me versos.",
        "A viagem era curta, e os versos pode ser que não fossem inteiramente maus. Sucedeu, porém, que, como eu estava cansado, fechei os olhos três ou quatro vezes; tanto bastou para que ele interrompesse a leitura e metesse os versos no bolso.",
        "No dia seguinte entrou a dizer de mim nomes feios, e acabou alcunhando-me Dom Casmurro. Os vizinhos, que não gostam dos meus hábitos reclusos e calados, deram curso à alcunha, que afinal pegou.",
        "Não consultes dicionários. Casmurro não está aqui no sentido que eles lhe dão, mas no que lhe pôs o vulgo de homem calado e metido consigo. Dom veio por ironia, para atribuir-me fumos de fidalgo.",
        "Tudo por estar cochilando! Também não achei melhor título para a minha narração; se não tiver outro daqui até ao fim do livro, vai este mesmo. O meu poeta do trem ficará sabendo que não lhe guardo rancor.",
    )

    val englishParagraphs = listOf(
        "Alice was beginning to get very tired of sitting by her sister on the bank, and of having nothing to do: once or twice she had peeped into the book her sister was reading, but it had no pictures or conversations in it, “and what is the use of a book,” thought Alice, “without pictures or conversations?”",
        "So she was considering in her own mind (as well as she could, for the hot day made her feel very sleepy and stupid), whether the pleasure of making a daisy-chain would be worth the trouble of getting up and picking the daisies, when suddenly a White Rabbit with pink eyes ran close by her.",
        "There was nothing so very remarkable in that; nor did Alice think it so very much out of the way to hear the Rabbit say to itself, “Oh dear! Oh dear! I shall be late!”",
        "But when the Rabbit actually took a watch out of its waistcoat-pocket, and looked at it, and then hurried on, Alice started to her feet, for it flashed across her mind that she had never before seen a rabbit with either a waistcoat-pocket, or a watch to take out of it.",
        "Burning with curiosity, she ran across the field after it, and fortunately was just in time to see it pop down a large rabbit-hole under the hedge. In another moment down went Alice after it, never once considering how in the world she was to get out again.",
    )

    val germanParagraphs = listOf(
        "Als Gregor Samsa eines Morgens aus unruhigen Träumen erwachte, fand er sich in seinem Bett zu einem ungeheueren Ungeziefer verwandelt.",
        "Er lag auf seinem panzerartig harten Rücken und sah, wenn er den Kopf ein wenig hob, seinen gewölbten, braunen, von bogenförmigen Versteifungen geteilten Bauch, auf dessen Höhe sich die Bettdecke, zum gänzlichen Niedergleiten bereit, kaum noch erhalten konnte.",
        "Seine vielen, im Vergleich zu seinem sonstigen Umfang kläglich dünnen Beine flimmerten ihm hilflos vor den Augen.",
        "„Was ist mit mir geschehen?“, dachte er. Es war kein Traum. Sein Zimmer, ein richtiges, nur etwas zu kleines Menschenzimmer, lag ruhig zwischen den vier wohlbekannten Wänden.",
        "Gregors Blick richtete sich dann zum Fenster, und das trübe Wetter – man hörte Regentropfen auf das Fensterblech aufschlagen – machte ihn ganz melancholisch.",
    )

    val books = listOf(
        Book(
            id = "alice",
            title = "Alice's Adventures in Wonderland",
            author = "Lewis Carroll",
            description = "Alice follows a White Rabbit down a rabbit-hole into a world of talking animals, " +
                "a Mad Hatter's tea party and a Queen who wants everyone's head.",
            language = BookLanguage.EN,
            coverPath = null,
            totalPages = 68,
            totalWords = 26_400,
            currentPage = 12,
            lastReadAt = NOW - 3 * HOUR,
            createdAt = NOW - 20 * DAY,
        ),
        Book(
            id = "dom-casmurro",
            title = "Dom Casmurro",
            author = "Machado de Assis",
            description = "Bento Santiago, já velho, decide contar a própria história: a infância ao lado de " +
                "Capitu, o seminário, o casamento e a dúvida que o acompanha até o fim.",
            language = BookLanguage.PT_BR,
            coverPath = null,
            totalPages = 132,
            totalWords = 52_100,
            currentPage = 48,
            lastReadAt = NOW - DAY,
            createdAt = NOW - 45 * DAY,
        ),
        Book(
            id = "die-verwandlung",
            title = "Die Verwandlung",
            author = "Franz Kafka",
            description = null,
            language = BookLanguage.DE,
            coverPath = null,
            totalPages = 54,
            totalWords = 19_300,
            currentPage = null,
            lastReadAt = null,
            createdAt = NOW - 2 * DAY,
        ),
        Book(
            id = "pride-and-prejudice",
            title = "Pride and Prejudice",
            author = "Jane Austen",
            description = "It is a truth universally acknowledged, that a single man in possession of a good " +
                "fortune, must be in want of a wife.",
            language = BookLanguage.EN,
            coverPath = null,
            totalPages = 310,
            totalWords = 122_000,
            currentPage = 5,
            lastReadAt = NOW - 9 * DAY,
            createdAt = NOW - 30 * DAY,
        ),
        Book(
            id = "bras-cubas",
            title = "Memórias Póstumas de Brás Cubas",
            author = "Machado de Assis",
            description = null,
            language = BookLanguage.PT_BR,
            coverPath = null,
            totalPages = 160,
            totalWords = 63_500,
            currentPage = 160,
            lastReadAt = NOW - 60 * DAY,
            createdAt = NOW - 90 * DAY,
        ),
        Book(
            id = "notas",
            title = "Notas de viagem",
            author = null,
            description = null,
            language = BookLanguage.OTHER,
            coverPath = null,
            totalPages = 12,
            totalWords = 4_100,
            currentPage = null,
            lastReadAt = null,
            createdAt = NOW - 5 * DAY,
        ),
    )

    val book = books.first()

    /** Fake pages: the sample paragraphs of the book's language, rotated so pages look different. */
    fun pagesFor(book: Book): List<BookPage> {
        val paragraphs = paragraphsFor(book.language)
        return (1..book.totalPages).map { pageNumber ->
            BookPage(
                pageNumber = pageNumber,
                paragraphs = List(paragraphs.size) { index -> paragraphs[(index + pageNumber) % paragraphs.size] },
            )
        }
    }

    fun pageSummariesFor(book: Book): List<PageSummary> {
        return pagesFor(book).map { page ->
            PageSummary(pageNumber = page.pageNumber, wordCount = page.paragraphs.sumOf(::countWords))
        }
    }

    fun paragraphsFor(language: BookLanguage): List<String> = when (language) {
        BookLanguage.PT_BR, BookLanguage.OTHER -> portugueseParagraphs
        BookLanguage.EN -> englishParagraphs
        BookLanguage.DE -> germanParagraphs
    }
}
