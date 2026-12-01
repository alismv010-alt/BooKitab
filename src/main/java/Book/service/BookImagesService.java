package Book.service;

import Book.controllerAdvicer.BookNotFoundException;
import Book.controllerAdvicer.ImageNotFoundException;
import Book.controllerAdvicer.InvalidImageException;
import Book.dto.BookImagesDTO;
import Book.entity.BookImagesEntity;
import Book.repository.BookImageRepository;
import Book.repository.DataBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BookImagesService {

    private static final int MAX_IMAGES = 5;

    private final BookImageRepository imageRepo;
    private final DataBookRepository bookRepo;
    private final ImageStorageService storage;

    public record ImageFile(Resource resource, String contentType) {}
    //record is a little class that contains 2 variables. (we need it for load method)

    @Transactional
    public List<BookImagesDTO> upload(Integer bookId, List<MultipartFile> files) {
        if (!bookRepo.existsById(bookId)) {
            throw new BookNotFoundException("Book not found with id: " + bookId);
        }

        List<MultipartFile> real = new ArrayList<>();
        if (files != null) {
            for (MultipartFile f : files) {
                if (!f.isEmpty()) {
                    real.add(f);
                }
            }
        }
        if (real.isEmpty()) {
            throw new InvalidImageException("Please choose at least one image");
        }

        long existing = imageRepo.countByBookId(bookId);
        if (existing + real.size() > MAX_IMAGES) {
            throw new InvalidImageException("A book can have at most " + MAX_IMAGES
                    + " images. This book already has " + existing + ".");
        }

        List<String> savedNames = new ArrayList<>();
        List<BookImagesDTO> result = new ArrayList<>();
        try {
            for (MultipartFile file : real) {
                String fileName = storage.save(file);
                savedNames.add(fileName);

                BookImagesEntity e = new BookImagesEntity();
                e.setBookId(bookId);
                e.setFileName(fileName);
                e.setContentType(file.getContentType().toLowerCase());
                BookImagesEntity saved = imageRepo.save(e);

                result.add(toDto(saved));
            }
            return result;
        } catch (RuntimeException ex) {
            for (String name : savedNames) {
                storage.delete(name);
            }
            throw ex;
        }
    }

    public ImageFile load(Integer bookId, Integer imageId) {
        BookImagesEntity e = imageRepo.findByIdAndBookId(imageId, bookId)
                .orElseThrow(() -> new ImageNotFoundException("Image not found with id: " + imageId));
        return new ImageFile(storage.load(e.getFileName()), e.getContentType());
    }

    @Transactional
    public void delete(Integer bookId, Integer imageId) {
        BookImagesEntity e = imageRepo.findByIdAndBookId(imageId, bookId)
                .orElseThrow(() -> new ImageNotFoundException("Image not found with id: " + imageId));
        imageRepo.delete(e); //delete image row in database.
        storage.delete(e.getFileName()); // delete image on disk.
    }

    @Transactional
    public void deleteAllForBook(Integer bookId) {
        List<BookImagesEntity> all = imageRepo.findByBookIdOrderByIdAsc(bookId);
        for (BookImagesEntity e : all) {
            storage.delete(e.getFileName()); // delete on disk
        }
        imageRepo.deleteAll(all); // delete image row from database
    }

    public Map<Integer, List<BookImagesDTO>> forBooks(Collection<Integer> bookIds) {
        Map<Integer, List<BookImagesDTO>> result = new HashMap<>();
        if (bookIds.isEmpty()) {
            return result;
        }
        for (BookImagesEntity e : imageRepo.findByBookIdInOrderByIdAsc(bookIds)) {
            List<BookImagesDTO> list = result.get(e.getBookId());
            if (list == null) {
                list = new ArrayList<>();
                result.put(e.getBookId(), list);
            }
            list.add(toDto(e));
        }
        return result;
    }

    private BookImagesDTO toDto(BookImagesEntity e) {
        return new BookImagesDTO(e.getId(), "/books/" + e.getBookId() + "/images/" + e.getId());
    }
}