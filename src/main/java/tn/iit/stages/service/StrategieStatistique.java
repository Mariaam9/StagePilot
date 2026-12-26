package tn.iit.stages.service;


import java.util.Map;

/** Contrat commun des calculs de statistiques des stages. */
public interface StrategieStatistique {
    String type();
    Map<String, Long> calculer();
}
