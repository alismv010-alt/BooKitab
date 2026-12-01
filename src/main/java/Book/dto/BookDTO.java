package Book.dto;

import Book.enums.BookCondition;
import Book.enums.BookGenre;
import Book.validation.ValidBookCondition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@ValidBookCondition
public class BookDTO {
    private Integer booksId;
    @NotBlank(message="Title is required")
    private String title;
    @NotNull(message="Author is required")
    private AuthorDTO authorId;
    @NotBlank(message="Price is required")
    private Float price;
    private boolean secondHand;
    private BookCondition condition;
    @Size(max=1000)
    private String description;
    @NotNull(message="Genre is required")
    private BookGenre genre;
    private List<BookImagesDTO> images = new ArrayList<>();
}
