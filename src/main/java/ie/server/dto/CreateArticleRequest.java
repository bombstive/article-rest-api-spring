package ie.server.dto;

import java.util.ArrayList;
import java.util.List;

public class CreateArticleRequest {

    private String articleTitle;
    private String summary;
    private String content;
    private List<String> references;

    public CreateArticleRequest() {
        this.references = new ArrayList<>();
    }

    public String getArticleTitle() {
        return articleTitle;
    }

    public void setArticleTitle(String articleTitle) {
        this.articleTitle = articleTitle;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getReferences() {
        return references;
    }

    public void setReferences(List<String> references) {
        if (references == null) {
            this.references = new ArrayList<>();
        } else {
            this.references = references;
        }
    }
}
