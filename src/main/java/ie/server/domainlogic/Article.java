package ie.server.domainlogic;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Article {

    private final long id;
    private String title;
    private String abstractText;
    private String content;
    private final List<String> references;
    private final long createdAt;
    private int citationCount;

    public Article(long id,
                   String title,
                   String abstractText,
                   String content,
                   List<String> references) {

        this.id = id;
        this.title = title;
        this.abstractText = abstractText;
        this.content = content;
        this.references = references != null ? new ArrayList<>(references) : new ArrayList<>();
        this.createdAt = Instant.now().toEpochMilli();
        this.citationCount = 0;
    }


    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAbstractText() {
        return abstractText;
    }

    public String getContent() {
        return content;
    }

    public List<String> getReferences() {
        return Collections.unmodifiableList(references);
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public int getCitationCount() {
        return citationCount;
    }


    public void addCitation() {
        this.citationCount++;
    }

    public void updateContent(String newTitle,
                              String newAbstract,
                              String newContent) {
                            
        if (newTitle != null && !newTitle.isBlank()) {
            this.title = newTitle;
        }
    
        if (newAbstract != null && !newAbstract.isBlank()) {
            this.abstractText = newAbstract;
        }
    
        if (newContent != null && !newContent.isBlank()) {
            this.content = newContent;
        }
    }
    
    }
