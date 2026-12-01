package kr.ac.konkuk;

import java.util.LinkedHashMap;
import java.util.Map;

public class Country {
    private int id;
    private String name;
    private String electricityNote;
    private String safetyNote;
    private String foodNote;
    private String climateNote;
    private String transportNote;
    private String travelAlertNote;

    public Country(int id, String name, String electricityNote,
                   String safetyNote, String foodNote, String climateNote,
                   String transportNote, String travelAlertNote) {
        this.id = id;
        this.name = name;
        this.electricityNote = electricityNote;
        this.safetyNote = safetyNote;
        this.foodNote = foodNote;
        this.climateNote = climateNote;
        this.transportNote = transportNote;
        this.travelAlertNote = travelAlertNote;
    }

    public int getId() { return id; }
    public String getName() { return name; }

    // 항목 순서를 유지하면서 콘솔과 GUI에 동일한 데이터를 제공한다.
    public Map<String, String> getCautionSections(City city) {
        Map<String, String> sections = new LinkedHashMap<>();
        sections.put("전기", formatNote(electricityNote, city.getElectricityNote()));
        sections.put("치안", formatNote(safetyNote, city.getSafetyNote()));
        sections.put("식사", formatNote(foodNote, city.getFoodNote()));
        sections.put("기후", formatNote(climateNote, city.getClimateNote()));
        sections.put("교통", formatNote(transportNote, city.getTransportNote()));
        sections.put("여행경보", formatNote(travelAlertNote, city.getTravelAlertNote()));
        return sections;
    }

    public String getCautionText(City city) {
        StringBuilder text = new StringBuilder();
        text.append("\n===== ").append(name).append(" / ")
                .append(city.getName()).append(" 여행 유의사항 =====\n");
        for (Map.Entry<String, String> section : getCautionSections(city).entrySet()) {
            if (!section.getValue().isEmpty()) {
                text.append("\n[").append(section.getKey()).append("]\n");
                text.append(section.getValue()).append("\n");
            }
        }
        text.append("\n======================================\n");
        return text.toString();
    }

    public void showCautions(City city) {
        System.out.print(getCautionText(city));
    }

    private String formatNote(String countryNote, String cityNote) {
        boolean hasCountry = countryNote != null && !countryNote.isBlank();
        boolean hasCity = cityNote != null && !cityNote.isBlank();
        StringBuilder text = new StringBuilder();
        if (hasCountry) text.append("국가 : ").append(countryNote);
        if (hasCity && (!hasCountry || !countryNote.trim().equals(cityNote.trim()))) {
            if (hasCountry) text.append("\n");
            text.append("도시 : ").append(cityNote);
        }
        return text.toString();
    }

    @Override
    public String toString() {
        return id + " : " + name;
    }
}
