package ie.server.service;

import ie.server.domainlogic.Article;

import java.util.*;
import java.util.stream.Collectors;

public class ArticleService {

    private static final Map<Long, Article> articlesById = new HashMap<>();
    private static final Map<String, Article> articlesByTitle = new HashMap<>();

    private static long idSequence = 1;

    public static synchronized Article createArticle(String title,
                                                     String summary,
                                                     String content,
                                                     List<String> references) {

        List<String> normalizedRefs = normalizeReferences(references);

        Article article = new Article(
                idSequence++,
                title,
                summary,
                content,
                normalizedRefs
        );

        storeArticle(article);
        updateCitationCounters(normalizedRefs);

        return article;
    }

    private static void storeArticle(Article article) {
        articlesById.put(article.getId(), article);
        articlesByTitle.put(article.getTitle(), article);
    }

    private static void updateCitationCounters(List<String> references) {

        for (String refTitle : references) {
            Article referenced = articlesByTitle.get(refTitle);

            if (referenced != null) {
                referenced.addCitation();
            }
        }
    }

    public static boolean articleExists(String title) {
        return articlesByTitle.containsKey(title);
    }

    public static Article findByTitle(String title) {
        return articlesByTitle.get(title);
    }

    public static Article findById(long id) {
        return articlesById.get(id);
    }

    public static List<String> validateReferences(List<String> references) {

        List<String> normalized = normalizeReferences(references);
        List<String> missing = new ArrayList<>();

        for (String ref : normalized) {
            if (!articlesByTitle.containsKey(ref)) {
                missing.add(ref);
            }
        }

        return missing;
    }

    public static List<Article> getReferencedArticles(long articleId) {

        Article article = articlesById.get(articleId);

        if (article == null) {
            return null;
        }

        List<Article> result = new ArrayList<>();

        for (String refTitle : article.getReferences()) {

            Article ref = articlesByTitle.get(refTitle);

            if (ref != null) {
                result.add(ref);
            }
        }

        return result;
    }

    public static List<Article> listArticlesOrdered() {

        List<Article> all = new ArrayList<>(articlesById.values());

        all.sort((a, b) -> {

            int citationCompare =
                    Integer.compare(b.getCitationCount(), a.getCitationCount());

            if (citationCompare != 0) {
                return citationCompare;
            }

            return Long.compare(b.getCreatedAt(), a.getCreatedAt());
        });

        return all;
    }

    public static List<Article> searchArticles(String query) {

        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }

        String keyword = query.trim().toLowerCase();

        List<Article> titleMatches = new ArrayList<>();
        List<Article> abstractMatches = new ArrayList<>();

        for (Article article : articlesById.values()) {

            String title =
                    Optional.ofNullable(article.getTitle()).orElse("").toLowerCase();

            String summary =
                    Optional.ofNullable(article.getAbstractText()).orElse("").toLowerCase();

            if (title.contains(keyword)) {
                titleMatches.add(article);
            }
            else if (summary.contains(keyword)) {
                abstractMatches.add(article);
            }
        }

        titleMatches.addAll(abstractMatches);
        return titleMatches;
    }

    private static List<String> normalizeReferences(List<String> refs) {

        if (refs == null) {
            return new ArrayList<>();
        }

        return refs.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(r -> !r.isEmpty())
                .collect(Collectors.toList());
    }
}
