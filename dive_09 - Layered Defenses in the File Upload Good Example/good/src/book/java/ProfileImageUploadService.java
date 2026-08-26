import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.boxedpath.PathSandbox;
import org.springframework.stereotype.Service;

@Service
public final class ProfileImageUploadService {
    private static final PathSandbox UPLOAD_SANDBOX =
        PathSandbox.boxroot("/noncritical/app/profile-image-uploads");

    private final ProfileImageRepository m_profileImageRepository;

    public ProfileImageUploadService(ProfileImageRepository profileImageRepository) {
        this.m_profileImageRepository = profileImageRepository;
    }

    public void assignProfileImage(
            AuthenticatedUser user,
            AcceptedProfileImage image
    ) throws IOException {
        ProfileImageId imageId = ProfileImageId.create();
        try (ProfileImageUpdateTransaction rollbackIfNotCommitted =
            m_profileImageRepository.stageNewImage(user.id(), imageId)
        ) {
            store(imageId, image);
            rollbackIfNotCommitted.commit();
            UploadSecurityLogger.acceptedProfileImage(
                user, imageId, image
            );
        }
    }

    private static void store(
            ProfileImageId imageId,
            AcceptedProfileImage image
    ) throws IOException {
        BoxedPath destination = UPLOAD_SANDBOX
                               .resolve(imageId.storageName());

        try (OutputStream output = Files.newOutputStream(
            destination,
            StandardOpenOption.CREATE_NEW,
            StandardOpenOption.WRITE
        )) {
            image.writeTo(output);
        }
    }
}
