import static com.example.jooq.tables.FileShares.FILE_SHARES;
import static com.example.jooq.tables.Files.FILES;
import java.nio.file.NoSuchFileException;
import java.util.UUID;
import org.jooq.DSLContext;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FileDownloadController {
    private final DSLContext m_dsl;
    private final FileStorage m_fileStorage;
    private final CurrentUser m_currentUser;

    public FileDownloadController(
            DSLContext dsl,
            FileStorage fileStorage,
            CurrentUser currentUser
    ) {
        this.m_dsl = dsl;
        this.m_fileStorage = fileStorage;
        this.m_currentUser = currentUser;
    }

    @GetMapping("/files/{fileId}")
    @PreAuthorize("hasAuthority('FILE_DOWNLOAD')")
    public ResponseEntity<Resource> download(
            @PathVariable FileId fileId
    ) {
        long userId = m_currentUser.requiredUserId();

        AuthorizedFileSnapshot snapshot = m_dsl.selectDistinct(
            FILES.ID,
            FILES.STORAGE_KEY,
            FILES.STORAGE_VERSION,
            FILES.CONTENT_TYPE,
            FILES.ORIGINAL_FILENAME
        )
            .from(FILES)
            .leftJoin(FILE_SHARES)
            .on(FILE_SHARES.FILE_ID.eq(FILES.ID))
            .where(FILES.ID.eq(fileId.value()))
            .and(
                FILES.OWNER_ID.eq(userId)
                    .or(FILE_SHARES.SHARED_WITH_USER_ID.eq(userId))
            )
            .fetchOptionalInto(AuthorizedFileSnapshot.class)
            .orElseThrow(() -> new AccessDeniedException("Forbidden or not found"));

        try {
            Resource resource = m_fileStorage.open(
                snapshot.storageKey(),
                snapshot.storageVersion()
            );

            String contentType = snapshot.contentType();
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
        } catch (NoSuchFileException ex) {
            // Translate storage deletion after the snapshot was
            // taken into the same outward result semantics.
            throw new AccessDeniedException("Forbidden or not found");
        }
    }

    private record AuthorizedFileSnapshot(
            UUID id,
            String storageKey,
            long storageVersion,
            String contentType,
            String originalFilename
    ) {
    }
}
