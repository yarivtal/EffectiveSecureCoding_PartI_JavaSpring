import java.util.UUID;

public record InvoiceStorageLocation(
        InvoiceYear year,
        InvoiceMonth month,
        UUID storageNamePartA,
        UUID storageNamePartB
) {
    public String yearFolderName() {
        return year.folderName();
    }

    public String monthFolderName() {
        return month.folderName();
    }

    public UUID uuid1() {
        return storageNamePartA;
    }

    public UUID uuid2() {
        return storageNamePartB;
    }
}
