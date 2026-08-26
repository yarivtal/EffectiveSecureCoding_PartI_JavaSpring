import java.io.IOException;
import java.nio.file.Path;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/profile")
public class ProfileImageController {
    private static final Path UPLOAD_DIR =
        Path.of("uploads/profile-images");

    @PostMapping("/image")
    public ResponseEntity<Void> uploadProfileImage(
            @RequestParam MultipartFile file
    ) throws IOException {
        String originalFilename = file.getOriginalFilename();

        if (!originalFilename.endsWith(".png")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                              "...");
        }

        Path destination = UPLOAD_DIR.resolve(originalFilename);
        file.transferTo(destination);

        return ResponseEntity.ok().build();
    }
}
