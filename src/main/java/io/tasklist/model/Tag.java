package io.tasklist.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tags")
@Data
@NoArgsConstructor
public class Tag {

    @Id
    private String slug;

    @Column(nullable = false)
    private String name;

    @Column(length = 7)
    private String color;

    public Tag(String slug, String name, String color) {
        this.slug = slug;
        this.name = name;
        this.color = color;
    }
}
