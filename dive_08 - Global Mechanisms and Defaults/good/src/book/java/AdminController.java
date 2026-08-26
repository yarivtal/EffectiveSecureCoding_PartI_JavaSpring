@RestController
@RequestMapping("/admin")
@PreAuthorize("denyAll()")
public class AdminController {
    @GetMapping("/status")
    @PreAuthorize("hasRole('ADMIN')")
    public String getStatus() {
        ...
    }
}
