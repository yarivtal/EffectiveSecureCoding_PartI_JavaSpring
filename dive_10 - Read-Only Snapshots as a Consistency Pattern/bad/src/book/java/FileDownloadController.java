import static com.example.jooq.tables.FileShares.FILE_SHARES;
import static com.example.jooq.tables.Files.FILES;
import com.example.files.FileRecord;
import org.jooq.DSLContext;
import org.springframework.core.io.Resource;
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

        boolean canView = m_dsl.fetchExists(
            m_dsl.selectOne()
                .from(FILES)
                .leftJoin(FILE_SHARES)
                .on(FILE_SHARES.FILE_ID.eq(FILES.ID))
                .where(FILES.ID.eq(fileId.value()))
                .and(
                    FILES.OWNER_ID.eq(userId)
                    .or(FILE_SHARES.SHARED_WITH_USER_ID.eq(userId))
                )
        );

        if (!canView) {
            throw new AccessDeniedException("Forbidden");
        }

        FileRecord file = m_dsl.select(
            FILES.STORAGE_KEY,
            FILES.STORAGE_VERSION,
            FILES.CONTENT_TYPE,
            FILES.ORIGINAL_FILENAME
        )
            .from(FILES)
            .where(FILES.ID.eq(fileId.value()))
            .fetchOptionalInto(FileRecord.class)
            .orElseThrow(() -> new AccessDeniedException("Forbidden or not found"));

        Resource resource = m_fileStorage.open(
            file.storageKey(),
            file.storageVersion()
        );

        return ResponseEntity.ok()
            .body(resource);
    }
}
