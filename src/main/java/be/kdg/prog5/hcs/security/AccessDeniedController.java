package be.kdg.prog5.hcs.security;

import lombok.NoArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller for the access denied page.
 * This controller handles the request for the access denied page.
 */
@Controller
@NoArgsConstructor
@RequestMapping("/access-denied")
public class AccessDeniedController {
    /**
     * Getter for the access denied page.
     *
     * @return the page name of the access denied page.
     */
    @GetMapping
    public String getAccessDeniedPage() {
        return "access-denied";
    }
}
