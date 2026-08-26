# Build Report

Maven verification has been run after installing Maven and a JDK. See `MAVEN_VERIFICATION.md` for full compiler output.

Summary:

- 38 generated projects.
- 35 projects were configured to compile book snippets.
- 3 projects preserve snippets but do not compile them because they contain literal omissions such as `...`.
- All 35 compile-enabled projects are verified by `mvn test`.

Statuses below are based on generation policy; Maven results are recorded separately in `MAVEN_VERIFICATION.md`.

## habit 01 - Think in Trust Boundaries / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: DisplayName.java, ProfilePageRenderer.java, UserProfile.java

## habit 01 - Think in Trust Boundaries / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ProfilePageRenderer_2.java, DisplayName.java, UserProfile.java

## habit 02 - Treat All External Input as Hostile Until Validated / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ImageType.java, ProfileController.java, StoredProfileImage.java

## habit 02 - Treat All External Input as Hostile Until Validated / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ImageType.java, ProfileController_2.java, StoredProfileImage.java

## habit 03 - Segregate Data / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ArrivalDate.java, GuestFullName.java, InvoiceController.java, InvoiceId.java, InvoiceRepository.java, InvoiceSearchRequest.java, InvoiceSearchResponse.java, InvoiceStorage.java, Pii.java

## habit 03 - Segregate Data / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ArrivalDate_2.java, GuestFullName_2.java, InvoiceController_2.java, InvoiceId.java, InvoiceRepository.java, InvoiceSearchRequest.java, InvoiceSearchResponse.java, InvoiceStorage_2.java, Pii.java

## habit 05 - Hide Security Complexity Behind Easy-To-Use-Securely Infrastructure / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ConstrainedMultipartFile.java, GuestFullName.java, InvoiceId.java, Pii.java, SensitiveDataMasker.java

## habit 05 - Hide Security Complexity Behind Easy-To-Use-Securely Infrastructure / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ConstrainedMultipartFile.java, GuestFullName.java, InvoiceId.java, Pii.java, SensitiveDataMasker.java

## habit 06 - Prefer Safer Formats Over Dangerous Formats / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ImportMode.java, InvoiceImportController.java, InvoiceImportRequest.java, InvoiceImportRowRequest.java, UserDetails.java, UserDetailsJsonCodec.java

## habit 06 - Prefer Safer Formats Over Dangerous Formats / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: InvoiceImportController_2.java, ImportMode.java, InvoiceImportRequest.java, InvoiceImportRowRequest.java, UserDetails.java, UserDetailsJsonCodec.java

## habit 07 - Design Failure Into The Happy Path / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: CCProcessorGateway.java, CCProcessorIdempotencyKey.java, CCProcessorMerchantReference.java, CCProcessorSession.java, CheckoutAttemptId.java, CheckoutAttemptRecord.java, CheckoutAttemptTransaction.java, CheckoutAttemptsRepository.java, CheckoutDemo.java, CheckoutSessionStart.java, CheckoutStaging.java, CheckoutStagingFactory.java, ExistingStartedSession.java, FinalizedCheckoutAttempt.java, ProviderSessionCreationRequired.java

## habit 08 - Centralize Security Mechanisms / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ApiExceptionHandler.java, ChatSummaryController.java, ChatThreadId.java

## habit 08 - Centralize Security Mechanisms / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ChatSummaryController_2.java, ApiExceptionHandler.java, ChatThreadId.java

## habit 09 - Restrict Globally, Relax Locally / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: AdminController_2.java, DefaultCacheHeadersWriter.java, SecurityConfiguration.java

## habit 09 - Restrict Globally, Relax Locally / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: AdminController_2.java, SecurityConfiguration_2.java, DefaultCacheHeadersWriter.java

## habit 09 - Restrict Globally, Relax Locally / variant-3
- Status: SKIPPED literal omission; snippets preserved but not added as Maven sources
- Snippets: AdminController_3.java, DefaultCacheHeadersWriter.java

## habit 09 - Restrict Globally, Relax Locally / variant-4
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: AdminController_4.java, DefaultCacheHeadersWriter.java

## habit 10 - Use Layered Defenses, Not Heroic Single Checks / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ProfileImageController.java

## habit 10 - Use Layered Defenses, Not Heroic Single Checks / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: ProfileImageController_2.java, AcceptedProfileImage.java

## habit 11 - Design Features for Race Safety / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: PaymentId.java, PaymentReleaseController.java, PaymentReleaseService.java, SecurityConfiguration.java

## habit 11 - Design Features for Race Safety / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: PaymentId.java, PaymentReleaseController_2.java, PaymentReleaseService.java, SecurityConfiguration.java

## habit 12 - Remember Web Security Is a Collaboration / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: BrowserSecurityConfiguration.java, ProfileHtmlSanitizer.java, ProfilePageController.java, ProfilePageTemplate.java, RichDisplayName.java

## habit 12 - Remember Web Security Is a Collaboration / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: BrowserSecurityConfiguration_2.java, ProfilePageController_2.java, ProfileHtmlSanitizer.java, ProfilePageTemplate.java, RichDisplayName.java

## habit 13 - Make Secure Coding the Default / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: CanonicalUuidParser.java, InvoiceAccessPolicy.java, InvoiceArchiveWebConfiguration.java, InvoiceDownloadController.java, InvoiceDownloadService.java, InvoiceId.java, InvoiceMonth.java, InvoiceStorageLocation.java, InvoiceYear.java, SecurityConfiguration.java

## habit 13 - Make Secure Coding the Default / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: CanonicalUuidParser.java, InvoiceAccessPolicy.java, InvoiceArchiveWebConfiguration.java, InvoiceDownloadController.java, InvoiceDownloadService.java, InvoiceId.java, InvoiceMonth.java, InvoiceStorageLocation.java, InvoiceYear.java, SecurityConfiguration_2.java

## dive 02 - Mass Assignment as a Boundary Failure / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: Pii.java, ProfileBio.java, ProfileController.java, ProfileTextValidation.java, PublicDisplayName.java, UpdateProfileRequest.java

## dive 02 - Mass Assignment as a Boundary Failure / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: Pii.java, ProfileController_2.java, ProfileBio.java, ProfileTextValidation.java, PublicDisplayName.java, UpdateProfileRequest.java

## dive 06 - Designing Safer API Ergonomics / bad
- Status: INTENDED buildable; plain Java process-launcher example
- Snippets: ProcessLauncher.java

## dive 06 - Designing Safer API Ergonomics / better
- Status: INTENDED buildable; plain Java process-launcher example
- Snippets: ServerTrustedCommand.java, ProcessLauncher.java

## dive 06 - Designing Safer API Ergonomics / good
- Status: INTENDED buildable; plain Java process-launcher example
- Snippets: ProcessLauncher.java

## dive 06 - Designing Safer API Ergonomics / best
- Status: INTENDED buildable; plain Java operation-specific image-converter example
- Snippets: ImageConverter.java, ImageConverterEngine.java, ImageConversionResult.java, ProcessLauncher.java

## dive 07 - When Authorization Must Travel Downstream / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: AdminController.java, AuthorizedReportAccess.java, ReportAccessAuthorizer.java, ReportService.java, ReportType.java

## dive 07 - When Authorization Must Travel Downstream / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: AdminController.java, AuthorizedReportAccess.java, ReportAccessAuthorizer.java, ReportService.java, ReportType.java

## dive 08 - Global Mechanisms and Defaults / bad
- Status: SKIPPED literal omission; snippets preserved but not added as Maven sources
- Snippets: AdminController.java, ApiExceptionHandler.java, SecurityConfiguration.java, SecurityEventConfiguration.java

## dive 08 - Global Mechanisms and Defaults / good
- Status: SKIPPED literal omission; snippets preserved but not added as Maven sources
- Snippets: AdminController_2.java, ApiExceptionHandler.java, SecurityConfiguration.java, SecurityEventConfiguration.java

## dive 09 - Layered Defenses in the File Upload Good Example / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: AcceptedProfileImage.java, ProfileImageController.java, ProfileImageId.java, ProfileImageUploadService.java, RejectedUploadException.java, UploadContext.java, UploadExceptionHandler.java, UploadRejectionReason.java, UploadSecurityLogger.java

## dive 10 - Read-Only Snapshots as a Consistency Pattern / bad
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: FileDownloadController.java, FileId.java, SecurityConfiguration.java

## dive 10 - Read-Only Snapshots as a Consistency Pattern / good
- Status: INTENDED buildable; snippets added as Maven sources
- Snippets: FileDownloadController_2.java, FileId.java, SecurityConfiguration.java
