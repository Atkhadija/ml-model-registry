package ma.inpt.mlmodelregistry.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "models")
public class MLModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @NotBlank
    @Size(min = 3, max = 50)
    private String name;

    @Size(min = 6, max = 1000)
    private String description;

    private String framework;

    private String version;

    private String artifactUrl;

    private int downloads = 0;

    @ElementCollection
    @CollectionTable(
            name = "model_tags",
            joinColumns = @JoinColumn(name = "model_id")
    )
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    private LocalDateTime publishDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    public MLModel() {
    }

    public MLModel(String name, String description, String framework,
                   String version, String artifactUrl,
                   List<String> tags, User owner) {
        this.name = name;
        this.description = description;
        this.framework = framework;
        this.version = version;
        this.artifactUrl = artifactUrl;
        this.tags = tags;
        this.owner = owner;
        this.downloads = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFramework() {
        return framework;
    }

    public void setFramework(String framework) {
        this.framework = framework;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getArtifactUrl() {
        return artifactUrl;
    }

    public void setArtifactUrl(String artifactUrl) {
        this.artifactUrl = artifactUrl;
    }

    public int getDownloads() {
        return downloads;
    }

    public void setDownloads(int downloads) {
        this.downloads = downloads;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public LocalDateTime getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(LocalDateTime publishDate) {
        this.publishDate = publishDate;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    @Override
    public String toString() {
        return "MLModel{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", framework='" + framework + '\'' +
                ", version='" + version + '\'' +
                ", artifactUrl='" + artifactUrl + '\'' +
                ", downloads=" + downloads +
                ", tags=" + tags +
                ", publishDate=" + publishDate +
                ", ownerId=" + (owner != null ? owner.getId() : null) +
                '}';
    }
}