package org.paddleproject.paddle.entity;

import lombok.Data;

@Data
public class Sentence {
    private String classification;
    private String text;

    public Sentence(String classification, String text) {
        this.classification = classification;
        this.text = text;
    }
}
