package com.socialapp.android.core.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

public final class Category {

    private final long id;
    @NonNull
    private final String name;
    @Nullable
    private final String slug;
    @Nullable
    private final String description;

    public Category(
            long id,
            @NonNull String name,
            @Nullable String slug,
            @Nullable String description
    ) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.description = description;
    }

    public long getId() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @Nullable
    public String getSlug() {
        return slug;
    }

    @Nullable
    public String getDescription() {
        return description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category)) return false;
        Category category = (Category) o;
        return id == category.id
                && Objects.equals(name, category.name)
                && Objects.equals(slug, category.slug)
                && Objects.equals(description, category.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, slug, description);
    }
}
