package ru.itk.jdbc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.itk.jdbc.dto.BookDto;
import ru.itk.jdbc.entity.Book;
import ru.itk.jdbc.repository.BookRepository;
import ru.itk.jdbc.request.BookRequest;

import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public BookDto getBookById(UUID id) {

        Optional<Book> book = bookRepository.findById(id);

        if (book.isEmpty()){
            throw new RuntimeException("Книга не найдена");
        }

        BookDto bookDto = new BookDto();
        bookDto.setId(book.get().getId());
        bookDto.setTitle(book.get().getTitle());
        bookDto.setAuthor(book.get().getAuthor());
        bookDto.setPublicationYear(book.get().getPublicationYear());

        return bookDto;

    }

    public BookDto createBook(BookRequest bookRequest) {

        validateBook(bookRequest);

        Book book = new Book();
        book.setAuthor(bookRequest.getAuthor());
        book.setAuthor(bookRequest.getAuthor());
        book.setPublicationYear(bookRequest.getPublicationYear());

        book = bookRepository.save(book);

        BookDto bookDto = new BookDto();
        bookDto.setId(book.getId());
        bookDto.setTitle(bookRequest.getTitle());
        bookDto.setAuthor(book.getAuthor());
        bookDto.setPublicationYear(book.getPublicationYear());

        return bookDto;

    }

    public BookDto updateBook(UUID id, BookRequest bookRequest) {

        validateBook(bookRequest);

        Optional<Book> bookOptional = bookRepository.findById(id);

        if (bookOptional.isEmpty()) {
            throw new RuntimeException("Книга не найдена");
        }

        Book updatedBook = bookOptional.get();
        updatedBook.setTitle(bookRequest.getTitle());
        updatedBook.setAuthor(bookRequest.getAuthor());
        updatedBook.setPublicationYear(bookRequest.getPublicationYear());

        updatedBook = bookRepository.save(updatedBook);

        BookDto bookDto = new BookDto();
        bookDto.setId(updatedBook.getId());
        bookDto.setTitle(bookRequest.getTitle());
        bookDto.setAuthor(updatedBook.getAuthor());
        bookDto.setPublicationYear(updatedBook.getPublicationYear());

        return bookDto;

    }

    public void deleteBook(UUID id) {
        bookRepository.deleteById(id);
    }

    private void validateBook(BookRequest bookRequest) {

        if (bookRequest.getTitle() == null || bookRequest.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Название книги не может быть пустым");
        }
        if (bookRequest.getAuthor() == null || bookRequest.getAuthor().trim().isEmpty()) {
            throw new IllegalArgumentException("Автор книги не может быть пустым");
        }
        if (bookRequest.getPublicationYear() == null || bookRequest.getPublicationYear() < 0) {
            throw new IllegalArgumentException("Год публикации должен быть положительным числом");
        }

    }

}
