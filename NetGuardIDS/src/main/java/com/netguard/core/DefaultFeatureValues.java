package com.netguard.core;

import com.netguard.model.NetworkFeatures;

/**
 * Fills missing features with values typical of normal traffic.
 * Used by Dashboard quick scan (8 inputs only).
 */
public class DefaultFeatureValues {

    public static NetworkFeatures applyDefaults(NetworkFeatures f) {

       
        if (f.getSrvCount()        == 0) f.setSrvCount(2);
        if (f.getSerrorRate()      == 0) f.setSerrorRate(0.0);
        if (f.getSrvSerrorRate()   == 0) f.setSrvSerrorRate(0.0);
        if (f.getRerrorRate()      == 0) f.setRerrorRate(0.0);
        if (f.getSrvRerrorRate()   == 0) f.setSrvRerrorRate(0.0);
        if (f.getSameSrvRate()     == 0) f.setSameSrvRate(1.0);
        if (f.getDiffSrvRate()     == 0) f.setDiffSrvRate(0.0);
        if (f.getSrvDiffHostRate() == 0) f.setSrvDiffHostRate(0.0);

       
        if (f.getDstHostCount()           == 0) f.setDstHostCount(255);
        if (f.getDstHostSrvCount()        == 0) f.setDstHostSrvCount(255);
        if (f.getDstHostSameSrvRate()     == 0) f.setDstHostSameSrvRate(1.0);
        if (f.getDstHostDiffSrvRate()     == 0) f.setDstHostDiffSrvRate(0.0);
        if (f.getDstHostSameSrcPortRate() == 0) f.setDstHostSameSrcPortRate(0.0);
        if (f.getDstHostSrvDiffHostRate() == 0) f.setDstHostSrvDiffHostRate(0.0);
        if (f.getDstHostSerrorRate()      == 0) f.setDstHostSerrorRate(0.0);
        if (f.getDstHostSrvSerrorRate()   == 0) f.setDstHostSrvSerrorRate(0.0);
        if (f.getDstHostRerrorRate()      == 0) f.setDstHostRerrorRate(0.0);
        if (f.getDstHostSrvRerrorRate()   == 0) f.setDstHostSrvRerrorRate(0.0);

        return f;
    }
}