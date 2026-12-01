package Book.service;

import Book.controllerAdvicer.ImageNotFoundException;
import Book.controllerAdvicer.InvalidImageException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Service
public class ImageStorageService {

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final Path root;

    //With the help of Value annotation. Java can read upload-dir value and constructor (relative("uploads/images")).
    public ImageStorageService(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        /*"Paths.get()" method transmit text to file path (upload-dir).
        we need exact location o file, therefor "toAbsolutePath()" method create absolute path.
        ("/Users/ali/projects/my-app/uploads/../uploads/images")
        normalize() method delete simplifies and eliminates the existing confusion.
        ("Users/ali/projects/my-app/uploads/images")*/
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        // if there is no directory for images, then create.
        Files.createDirectories(root);
    }

    public String save(MultipartFile file) { //Multipart is s spring type that saves file's name, type, size.
        String type = file.getContentType();
        String ext = (type == null) ? null : EXTENSIONS.get(type.toLowerCase());
        if (file.isEmpty() || ext == null) {
            throw new InvalidImageException("Only JPG, PNG and WEBP images are allowed");
        }
        String fileName = UUID.randomUUID() + ext;
        try {
            //"root.resolve()" unit path (root) and new fileName.
            //"file.transferTo()" send image to location.
            file.transferTo(root.resolve(fileName));
        } catch (IOException e) {
            throw new IllegalStateException("Could not save the image", e);
        }
        return fileName;
    }

    public Resource load(String fileName) {
        Path path = root.resolve(fileName);
        if (!Files.isReadable(path)) {
            throw new ImageNotFoundException("Image file not found");
        }
        return new FileSystemResource(path);
        //FileSystemResource wraps a file on the disk into a readable Resource object that Spring understands.
    }

    public void delete(String fileName) {
        try {
            Files.deleteIfExists(root.resolve(fileName));
        } catch (IOException ignored) {
        }
    }
}
