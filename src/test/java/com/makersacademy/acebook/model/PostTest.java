package com.makersacademy.acebook.model;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PostTest {

    private Post post;

    @BeforeEach
    public void setUp() {
        post = new Post("Test Title", "hello", "image.jpg", 0);
    }

    @Test
    public void postHasContent() {
        assertThat(post.getContent(), containsString("hello"));
    }

    @Test
    public void postHasTitle() {
        assertThat(post.getTitle(), equalTo("Test Title"));
    }

    @Test
    public void postHasImageUrl() {
        assertThat(post.getImageUrl(), equalTo("image.jpg"));
    }

    @Test
    public void postHasVisibility() {
        assertThat(post.getVisibility(), equalTo(0));
    }

}
