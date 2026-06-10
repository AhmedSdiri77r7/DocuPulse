package tn.esprit.inalteradocs.controller;
import tn.esprit.inalteradocs.dto.PublicArticleDetailDto;
import tn.esprit.inalteradocs.dto.PublicArticleListItemDto;
import tn.esprit.inalteradocs.service.PublicArticleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/articles")
public class PublicArticleController {

    private final PublicArticleService publicArticleService;

    public PublicArticleController(PublicArticleService publicArticleService) {
        this.publicArticleService = publicArticleService;
    }

    @GetMapping
    public List<PublicArticleListItemDto> list(
            @RequestParam(name = "languageGroup", required = false) String languageGroup
    ) {
        return publicArticleService.list(languageGroup);
    }

    @GetMapping("/{slug}")
    public PublicArticleDetailDto detail(@PathVariable String slug) {
        return publicArticleService.detail(slug);
    }
}