package ru.itk.jdbc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itk.jdbc.dto.BookDto;
import ru.itk.jdbc.entity.Book;
import ru.itk.jdbc.repository.BookRepository;
import ru.itk.jdbc.request.BookRequest;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private UUID bookId;
    private Book book;
    private BookRequest bookRequest;

    @BeforeEach
    void setUp() {
        bookId = UUID.randomUUID();

        book = new Book();
        book.setId(bookId);
        book.setTitle("Война и мир");
        book.setAuthor("Лев Толстой");
        book.setPublicationYear(1869);

        bookRequest = new BookRequest();
        bookRequest.setTitle("Преступление и наказание");
        bookRequest.setAuthor("Федор Достоевский");
        bookRequest.setPublicationYear(1866);
    }

    @Test
    void getBookById_whenBookExists_thenSuccess() {

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

        BookDto result = bookService.getBookById(bookId);

        assertNotNull(result);
        assertEquals(bookId, result.getId());
        assertEquals("Война и мир", result.getTitle());
        assertEquals("Лев Толстой", result.getAuthor());
        assertEquals(1869, result.getPublicationYear());

        verify(bookRepository, times(1)).findById(bookId);

    }

    @Test
    void getBookById_whenBookDoesNotExist_thenThrowException() {

        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> bookService.getBookById(bookId));

        assertEquals("Книга не найдена", exception.getMessage());

        verify(bookRepository, times(1)).findById(bookId);

    }

    @Test
    void createBook_whenRequestIsValid_thenSuccess() {

        Book savedBook = new Book();
        savedBook.setId(bookId);
        savedBook.setTitle(bookRequest.getTitle());
        savedBook.setAuthor(bookRequest.getAuthor());
        savedBook.setPublicationYear(bookRequest.getPublicationYear());

        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);

        BookDto result = bookService.createBook(bookRequest);

        assertNotNull(result);
        assertEquals(bookId, result.getId());
        assertEquals(bookRequest.getTitle(), result.getTitle());
        assertEquals(bookRequest.getAuthor(), result.getAuthor());
        assertEquals(bookRequest.getPublicationYear(), result.getPublicationYear());

        verify(bookRepository, times(1)).save(any(Book.class));

    }

    @Test
    void createBook_whenTitleIsEmpty_thenThrowException() {

        bookRequest.setTitle("");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bookService.createBook(bookRequest));

        assertEquals("Название книги не может быть пустым", exception.getMessage());

        verify(bookRepository, never()).save(any(Book.class));

    }

    @Test
    void createBook_whenAuthorIsNull_thenThrowException() {

        bookRequest.setAuthor(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bookService.createBook(bookRequest));

        assertEquals("Автор книги не может быть пустым", exception.getMessage());

        verify(bookRepository, never()).save(any(Book.class));

    }

    @Test
    void createBook_whenPublicationYearIsNegative_thenThrowException() {

        bookRequest.setPublicationYear(-2000);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bookService.createBook(bookRequest));

        assertEquals("Год публикации должен быть положительным числом", exception.getMessage());

        verify(bookRepository, never()).save(any(Book.class));

    }

    @Test
    void updateBook_whenBookExistsAndRequestIsValid_thenSuccess() {

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

        Book updatedBook = new Book();
        updatedBook.setId(bookId);
        updatedBook.setTitle(bookRequest.getTitle());
        updatedBook.setAuthor(bookRequest.getAuthor());
        updatedBook.setPublicationYear(bookRequest.getPublicationYear());

        when(bookRepository.save(any(Book.class))).thenReturn(updatedBook);

        BookDto result = bookService.updateBook(bookId, bookRequest);

        assertNotNull(result);
        assertEquals(bookId, result.getId());
        assertEquals(bookRequest.getTitle(), result.getTitle());
        assertEquals(bookRequest.getAuthor(), result.getAuthor());
        assertEquals(bookRequest.getPublicationYear(), result.getPublicationYear());

        verify(bookRepository, times(1)).findById(bookId);
        verify(bookRepository, times(1)).save(any(Book.class));

    }

    @Test
    void updateBook_whenBookDoesNotExist_thenThrowException() {

        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> bookService.updateBook(bookId, bookRequest));

        assertEquals("Книга не найдена", exception.getMessage());

        verify(bookRepository, times(1)).findById(bookId);
        verify(bookRepository, never()).save(any(Book.class));

    }

    @Test
    void updateBook_whenTitleIsEmpty_thenThrowException() {

        bookRequest.setTitle("");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bookService.updateBook(bookId, bookRequest));

        assertEquals("Название книги не может быть пустым", exception.getMessage());

        verify(bookRepository, never()).findById(any(UUID.class));
        verify(bookRepository, never()).save(any(Book.class));

    }

    @Test
    void updateBook_whenAuthorIsEmpty_thenThrowException() {

        bookRequest.setAuthor("");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bookService.updateBook(bookId, bookRequest));

        assertEquals("Автор книги не может быть пустым", exception.getMessage());

        verify(bookRepository, never()).findById(any(UUID.class));
        verify(bookRepository, never()).save(any(Book.class));

    }

    @Test
    void deleteBook_whenBookIsExist_thenSuccess() {

        bookService.deleteBook(bookId);

        verify(bookRepository, times(1)).deleteById(bookId);

    }

    @Test
    void deleteBook_whenBookNotExist_thenNotThrowException() {

        assertDoesNotThrow(() -> bookService.deleteBook(bookId));

        verify(bookRepository, times(1)).deleteById(bookId);

    }

}