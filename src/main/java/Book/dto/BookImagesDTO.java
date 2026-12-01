package Book.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookImagesDTO {
    private Integer id;
    private String url;   // /books/5/images/12
}