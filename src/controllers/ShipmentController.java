package controllers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import models.Shipment;

public class ShipmentController {

  public Set<Shipment> filterAndOrderShipments(
      List<Shipment> shipments,
      double minimumVolume) {

    Comparator<Shipment> comparator = new Comparator<Shipment>() {
      @Override
      public int compare(Shipment s1, Shipment s2) {

        double v1 = s1.getDimensions().getVolume();
        double v2 = s2.getDimensions().getVolume();

        // Duplicados
        if (v1 == v2 &&
            s1.getTrackingCode().equalsIgnoreCase(s2.getTrackingCode())) {
          return 0;
        }

        // Volumen descendente
        if (v1 > v2)
          return -1;
        if (v1 < v2)
          return 1;

        // Código ascendente
        return s1.getTrackingCode()
            .compareToIgnoreCase(s2.getTrackingCode());
      }
    };

    Set<Shipment> resultado = new TreeSet<>(comparator);

    for (Shipment s : shipments) {
      if (s.getDimensions().getVolume() >= minimumVolume) {
        resultado.add(s);
      }
    }

    return resultado;
  }

  public List<Shipment> classifyAndExtractShipments(
      List<Shipment> shipments,
      String requestedCategory) {

    Map<String, Set<Shipment>> categorias = new TreeMap<>();

    Comparator<Shipment> comparator = new Comparator<Shipment>() {
      @Override
      public int compare(Shipment s1, Shipment s2) {

        // Duplicados
        if (s1.getPriority() == s2.getPriority()
            && s1.getTrackingCode().equalsIgnoreCase(s2.getTrackingCode())) {
          return 0;
        }

        // Prioridad descendente
        if (s1.getPriority() > s2.getPriority())
          return -1;
        if (s1.getPriority() < s2.getPriority())
          return 1;

        // Código ascendente
        return s1.getTrackingCode()
            .compareToIgnoreCase(s2.getTrackingCode());
      }
    };

    categorias.put("BULKY", new TreeSet<>(comparator));
    categorias.put("LIGHT", new TreeSet<>(comparator));
    categorias.put("REGULAR", new TreeSet<>(comparator));

    for (Shipment s : shipments) {

      double volumen = s.getDimensions().getVolume();
      double peso = s.getDimensions().getWeight();

      if (volumen >= 120000 || peso >= 25) {
        categorias.get("BULKY").add(s);
      } else if (volumen >= 30000) {
        categorias.get("REGULAR").add(s);
      } else {
        categorias.get("LIGHT").add(s);
      }
    }

    if (requestedCategory == null) {
      return new ArrayList<>();
    }

    String categoria = requestedCategory.trim().toUpperCase();

    if (!categorias.containsKey(categoria)) {
      return new ArrayList<>();
    }

    return new ArrayList<>(categorias.get(categoria));
  }
}