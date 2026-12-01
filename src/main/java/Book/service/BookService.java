package Book.service;

import Book.dto.BookDTO;
import Book.dto.BookImagesDTO;
import Book.entity.BookEntity;
import Book.mapStruct.BookMapper;
import Book.repository.DataBookRepository;
import Book.specification.BookSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BookService {
    private final DataBookRepository datarepo;
    private final BookMapper bookMapper;
    private final BookImagesService imageService;

    public Page<BookDTO> getList(String title, String authorName,
                                 Float price, Integer id, Pageable pageable)
    {
        Specification<BookEntity> spec = Specification
                .where(BookSpecification.titleContains(title))
                .and(BookSpecification.priceEquals(price))
                .and(BookSpecification.idEquals(id))
                .and(BookSpecification.authorNameContains(authorName));

        // 1) books (in one page), in dto converted form
        Page<BookDTO> page = datarepo.findAll(spec, pageable)
                .map(bookMapper::toDTO);

        // 2) ids of books
        List<Integer> ids = page.getContent().stream()
                .map(BookDTO::getBooksId)
                .toList();

        // 3) get each of them images by 1 query
        Map<Integer, List<BookImagesDTO>> imagesByBook = imageService.forBooks(ids);

        // 4) puts its own image for every book of dto
        page.getContent().forEach(dto ->
                dto.setImages(imagesByBook.getOrDefault(dto.getBooksId(), List.of())));

        return page;
    }
    public BookDTO create(BookDTO dto) {
        BookEntity saved = datarepo.save(bookMapper.toEntity(dto));
        BookDTO result = bookMapper.toDTO(saved);
        result.setImages(new ArrayList<>());
        return result;
    }
    public void update (BookDTO dto) {
        datarepo.save(bookMapper.toEntity(dto));
    }
    public void delete(Integer id) {
        imageService.deleteAllForBook(id);   // first images are deleting: both database rows, and files)
        datarepo.deleteById(id);             // then book
    }
}
