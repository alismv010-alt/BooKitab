package Book.repository;

import Book.entity.BookImagesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookImageRepository extends JpaRepository<BookImagesEntity, Integer> {

    List<BookImagesEntity> findByBookIdOrderByIdAsc(Integer bookId);

    List<BookImagesEntity> findByBookIdInOrderByIdAsc(Collection<Integer> bookIds);

    Optional<BookImagesEntity> findByIdAndBookId(Integer id, Integer bookId);

    long countByBookId(Integer bookId);
}