package Book.controller;

import Book.dto.BookImagesDTO;
import Book.service.BookImagesService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/books/{bookId}/images")
@RequiredArgsConstructor
public class BookImageController {

    private final BookImagesService imageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<BookImagesDTO> upload(@PathVariable Integer bookId,
                                     @RequestParam("files") List<MultipartFile> files) {
        return imageService.upload(bookId, files);
    }

    @GetMapping("/{imageId}")
    public ResponseEntity<Resource> get(@PathVariable Integer bookId,
                                        @PathVariable Integer imageId) {
        BookImagesService.ImageFile file = imageService.load(bookId, imageId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)))
                .body(file.resource());
    }

    @DeleteMapping("/{imageId}")
    public void delete(@PathVariable Integer bookId, @PathVariable Integer imageId) {
        imageService.delete(bookId, imageId);
    }
}