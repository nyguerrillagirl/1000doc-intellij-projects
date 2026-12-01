package brainycode.tool;

import java.util.Map;

public final class BookProcessorFactory {
    private static final Map<BookType, BookProcessor> BOOK_PROCESSORS =
    Map.of(
        BookType.PDF, new PdfProcessor(),
        BookType.EPUB, new EpubProcessor(),
        BookType.DOCX, new DocxProcessor(),
        BookType.TXT, new TextProcessor()
    );

    private BookProcessorFactory() {
    }

    public static BookProcessor getProcessor(BookType bookType){
        return BOOK_PROCESSORS.get(bookType));
    }
}
