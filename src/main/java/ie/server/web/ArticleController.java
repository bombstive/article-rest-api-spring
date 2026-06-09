package ie.server.web;

import ie.server.domainlogic.Article;
import ie.server.dto.CreateArticleRequest;
import ie.server.service.ArticleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class ArticleController {

    @GetMapping("/")
    public ResponseEntity<List<Article>> root() {
        return ResponseEntity.ok(ArticleService.listArticlesOrdered());
    }

    @GetMapping("/articles")
    public ResponseEntity<List<Article>> getArticles(
            @RequestParam(required = false) String q) {

        if (q != null && !q.trim().isEmpty()) {
            return ResponseEntity.ok(ArticleService.searchArticles(q));
        }

        return ResponseEntity.ok(ArticleService.listArticlesOrdered());
    }

    @GetMapping("/articles/{idOrTitle}")
    public ResponseEntity<?> getArticleByIdOrTitle(@PathVariable String idOrTitle) {
        Article article;

        try {
            long id = Long.parseLong(idOrTitle);
            article = ArticleService.findById(id);
        } catch (NumberFormatException e) {
            article = ArticleService.findByTitle(idOrTitle);
        }

        if (article == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Article not found"));
        }

        return ResponseEntity.ok(article);
    }

    @GetMapping("/articles/{idOrTitle}/references")
    public ResponseEntity<?> getReferencesByIdOrTitle(@PathVariable String idOrTitle) {

        Article article;

        try {
            long id = Long.parseLong(idOrTitle);
            article = ArticleService.findById(id);
        } catch (NumberFormatException e) {
            article = ArticleService.findByTitle(idOrTitle);
        }

        if (article == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Article not found"));
        }

        List<Article> references = ArticleService.getReferencedArticles(article.getId());

        return ResponseEntity.ok(references);
    }

    @PostMapping("/articles")
    public ResponseEntity<?> createArticle(@RequestBody CreateArticleRequest request) {

        if (request.getArticleTitle() == null || request.getArticleTitle().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Article title is required"));
        }

        if (request.getSummary() == null || request.getSummary().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Article summary is required"));
        }

        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Article content is required"));
        }

        String title = request.getArticleTitle().trim();

        if (ArticleService.articleExists(title)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Article with this title already exists"));
        }

        List<String> missingRefs =
                ArticleService.validateReferences(request.getReferences());

        if (!missingRefs.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "error", "Some references do not exist",
                            "missingReferences", missingRefs
                    ));
        }

        Article article = ArticleService.createArticle(
                title,
                request.getSummary().trim(),
                request.getContent().trim(),
                request.getReferences()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(article);
    }

    @GetMapping("/new")
    public ResponseEntity<?> createArticleFromUrl(
            @RequestParam String title,
            @RequestParam String summary,
            @RequestParam String content,
            @RequestParam(required = false) String refs) {

        if (title.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Title cannot be empty"));
        }

        if (summary.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Summary cannot be empty"));
        }

        if (content.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Content cannot be empty"));
        }

        if (ArticleService.articleExists(title)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Article with this title already exists"));
        }

        List<String> references =
                (refs == null || refs.isBlank())
                        ? List.of()
                        : List.of(refs.split(","));

        List<String> missing =
                ArticleService.validateReferences(references);

        if (!missing.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "error", "Some references do not exist",
                            "missingReferences", missing
                    ));
        }

        Article article =
                ArticleService.createArticle(title, summary, content, references);

        return ResponseEntity.status(HttpStatus.CREATED).body(article);
    }
}
