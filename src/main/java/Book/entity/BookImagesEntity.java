package Book.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Audited;

@Entity
@Table(name="book_images")
@Data
public class BookImagesEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;
    Integer bookId;
    String fileName;
    String contentType;
}
