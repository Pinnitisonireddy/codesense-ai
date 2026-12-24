package codeSenseAI.controller;

import codeSenseAI.service.CodeReviewService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/review")
@CrossOrigin(origins = "*")
public class CodeReviewController {

    private final CodeReviewService codeReviewService;

    public CodeReviewController(CodeReviewService codeReviewService) {
        this.codeReviewService = codeReviewService;
    }

    @PostMapping
    public String reviewCode(@RequestBody String code) {

        return codeReviewService.reviewCode(code);

    }
}