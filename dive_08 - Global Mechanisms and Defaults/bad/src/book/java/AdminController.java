@RestController
@RequestMapping("/admin")
@PreAuthorize("denyAll()")
public class AdminController {
    ...
}
