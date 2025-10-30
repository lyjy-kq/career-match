package org.paddleproject.paddle.entity;

import lombok.Data;

@Data
public class Charts {
    String chartName;
    String classification;
    String data;
    int addition;

    public Charts(String chartName, String data) {
        this.chartName = chartName;
        this.classification = "0";
        this.data = data;
        this.addition = -1;
    }

    public Charts(String chartName, String data, String classification) {
        this.chartName = chartName;
        this.data = data;
        this.classification = classification;
    }

    public Charts(String chartName, String classification, String data, int addition) {
        this.chartName = chartName;
        this.data = data;
        this.addition = addition;
        this.classification = classification;
    }

}
