package kr.ac.konkuk;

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

    // 콘솔과 Swing에서 같은 유의사항 문자열을 사용한다.
    public String getCautionText(City city) {
        StringBuilder text = new StringBuilder();
        text.append("\n===== ").append(name).append(" / ")
                .append(city.getName()).append(" 여행 유의사항 =====\n");
        appendNote(text, "전기", electricityNote, city.getElectricityNote());
        appendNote(text, "치안", safetyNote, city.getSafetyNote());
        appendNote(text, "식사", foodNote, city.getFoodNote());
        appendNote(text, "기후", climateNote, city.getClimateNote());
        appendNote(text, "교통", transportNote, city.getTransportNote());
        appendNote(text, "여행경보", travelAlertNote, city.getTravelAlertNote());
        text.append("\n======================================\n");
        return text.toString();
    }

    public void showCautions(City city) {
        System.out.print(getCautionText(city));
    }

    private void appendNote(StringBuilder text, String title,
                            String countryNote, String cityNote) {
        boolean hasCountry = countryNote != null && !countryNote.isBlank();
        boolean hasCity = cityNote != null && !cityNote.isBlank();
        if (!hasCountry && !hasCity) return;

        text.append("\n[").append(title).append("]\n");
        if (hasCountry) text.append("국가 : ").append(countryNote).append("\n");
        if (hasCity && (!hasCountry || !countryNote.trim().equals(cityNote.trim()))) {
            text.append("도시 : ").append(cityNote).append("\n");
        }
    }

    @Override
    public String toString() {
        return id + " : " + name;
    }
}
