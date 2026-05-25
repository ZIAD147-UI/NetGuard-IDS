package com.netguard.core;

import com.netguard.model.NetworkFeatures;

public class FeaturePreprocessor {

    private final DefaultFeatureValues defaults = new DefaultFeatureValues();

   
    public String prepareForML(NetworkFeatures features) {
        DefaultFeatureValues.applyDefaults(features);
        return FeatureBuilder.toJson(features);
    }


    public String prepareForMLRaw(NetworkFeatures features) {
        return FeatureBuilder.toJson(features);
    }
}