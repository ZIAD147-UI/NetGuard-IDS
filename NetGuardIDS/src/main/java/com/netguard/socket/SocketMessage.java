package com.netguard.socket;

import java.util.List;

public class SocketMessage {

    public String label;
    public double confidence;
    public List<FeatureImportance> feature_importance;

    public static class FeatureImportance {
        public String feature;
        public double importance;

        public String getFeature()    { return feature; }
        public double getImportance() { return importance; }
    }

    public String getLabel()      { return label; }
    public double getConfidence() { return confidence; }

    public List<FeatureImportance> getFeatureImportance() {
        return feature_importance;
    }
}