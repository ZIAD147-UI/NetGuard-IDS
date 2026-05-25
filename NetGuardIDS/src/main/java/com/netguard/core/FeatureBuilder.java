/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.core;

import com.netguard.model.NetworkFeatures;
import com.google.gson.Gson;
import java.util.LinkedHashMap;
import java.util.Map;


public class FeatureBuilder {

    private static final Gson gson = new Gson();

    public static String toJson(NetworkFeatures f) {
        Map<String, Object> map = new LinkedHashMap<>();

        map.put("duration",          f.getDuration());
        map.put("service",           f.getService());
        map.put("src_bytes",         f.getSrcBytes());
        map.put("dst_bytes",         f.getDstBytes());
        map.put("wrong_fragment",    f.getWrongFragment());
        map.put("hot",               f.getHot());
        map.put("num_failed_logins", f.getNumFailedLogins());
        map.put("logged_in",         f.getLoggedIn());
        map.put("num_compromised",   f.getNumCompromised());
        map.put("is_guest_login",    f.getIsGuestLogin());
        map.put("count",             f.getCount());
        map.put("srv_count",         f.getSrvCount());
        map.put("serror_rate",       f.getSerrorRate());
        map.put("srv_serror_rate",   f.getSrvSerrorRate());
        map.put("rerror_rate",       f.getRerrorRate());
        map.put("srv_rerror_rate",   f.getSrvRerrorRate());
        map.put("same_srv_rate",     f.getSameSrvRate());
        map.put("diff_srv_rate",     f.getDiffSrvRate());
        map.put("srv_diff_host_rate",f.getSrvDiffHostRate());
        map.put("dst_host_count",              f.getDstHostCount());
        map.put("dst_host_srv_count",          f.getDstHostSrvCount());
        map.put("dst_host_same_srv_rate",      f.getDstHostSameSrvRate());
        map.put("dst_host_diff_srv_rate",      f.getDstHostDiffSrvRate());
        map.put("dst_host_same_src_port_rate", f.getDstHostSameSrcPortRate());
        map.put("dst_host_srv_diff_host_rate", f.getDstHostSrvDiffHostRate());
        map.put("dst_host_serror_rate",        f.getDstHostSerrorRate());
        map.put("dst_host_srv_serror_rate",    f.getDstHostSrvSerrorRate());
        map.put("dst_host_rerror_rate",        f.getDstHostRerrorRate());
        map.put("dst_host_srv_rerror_rate",    f.getDstHostSrvRerrorRate());
        map.put("num_access_files",  f.getNumAccessFiles());
        map.put("protocol_type",     f.getProtocolType());
        map.put("flag",              f.getFlag());

        return gson.toJson(map);
    }
}