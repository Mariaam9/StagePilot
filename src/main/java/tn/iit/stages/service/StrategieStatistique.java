package tn.iit.stages.service;


import java.util.Map;

public interface StrategieStatistique {
    String type();
    Map<String, Long> calculer();
}
