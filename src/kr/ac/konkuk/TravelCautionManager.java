package kr.ac.konkuk;

import java.sql.*;
import java.util.*;

public class TravelCautionManager {
    private Map<Integer, Country> countries = new HashMap<>();
    private Map<Integer, City> cities = new HashMap<>();
    private final Map<String, String> continents = new HashMap<>();

    public TravelCautionManager() throws SQLException {
        initContinents();
        try (Connection conn = Database.openConnection()) {
            loadCountries(conn);
            loadCities(conn);
        }
    }

    // 현재 DB의 47개 국가를 이름으로 분류한다. DB 스키마 변경 없음.
    private void initContinents() {
        addContinent("아시아", new String[]{"베트남", "태국", "필리핀", "싱가포르",
                "말레이시아", "인도네시아", "캄보디아", "라오스", "브루나이", "미얀마",
                "일본", "중국", "대만", "몽골", "튀르키예", "아랍에미리트", "인도", "네팔", "아프가니스탄"});
        addContinent("유럽", new String[]{"영국", "프랑스", "이탈리아", "독일", "스페인",
                "포르투갈", "네덜란드", "스위스", "오스트리아", "체코", "그리스", "크로아티아", "헝가리", "우크라이나"});
        addContinent("북아메리카", new String[]{"미국", "캐나다", "멕시코"});
        addContinent("남아메리카", new String[]{"브라질", "아르헨티나", "칠레", "페루", "베네수엘라"});
        addContinent("아프리카", new String[]{"모로코", "남아프리카공화국", "이집트", "소말리아"});
        addContinent("오세아니아", new String[]{"호주", "뉴질랜드"});
    }

    private void addContinent(String continent, String[] names) {
        for (String name : names) continents.put(name, continent);
    }

    private boolean isInContinent(Country country, String continent) {
        if ("전체".equals(continent)) return true;
        return country != null && continent.equals(continents.get(country.getName()));
    }

    public List<Country> getCountriesByContinent(String continent) {
        List<Country> results = new ArrayList<>();
        for (Country country : countries.values()) {
            if (isInContinent(country, continent)) results.add(country);
        }
        results.sort(new CountryNameComparator());
        return results;
    }

    private static class CountryNameComparator implements Comparator<Country> {
        @Override
        public int compare(Country first, Country second) {
            return first.getName().compareTo(second.getName());
        }
    }

    // countryId == -1이면 선택한 대륙 전체의 도시를 검색한다.
    public List<City> searchCities(String keyword, String continent, int countryId) {
        List<City> results = new ArrayList<>();
        for (City city : searchCities(keyword)) {
            if (isInContinent(countries.get(city.getCountryId()), continent)
                    && (countryId == -1 || city.getCountryId() == countryId)) {
                results.add(city);
            }
        }
        return results;
    }

    private void loadCountries(Connection conn) throws SQLException {
        String sql = "SELECT id, name, electricity_note, safety_note, " +
                "food_note, climate_note, transport_note, travel_alert_note " +
                "FROM countries";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Country country = new Country(rs.getInt("id"), rs.getString("name"),
                        rs.getString("electricity_note"), rs.getString("safety_note"),
                        rs.getString("food_note"), rs.getString("climate_note"),
                        rs.getString("transport_note"), rs.getString("travel_alert_note"));
                countries.put(country.getId(), country);
            }
        }
    }

    private void loadCities(Connection conn) throws SQLException {
        String sql = "SELECT id, name, country, electricity_note, " +
                "safety_note, food_note, climate_note, transport_note, " +
                "travel_alert_note FROM cities";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                City city = new City(rs.getInt("id"), rs.getString("name"),
                        rs.getInt("country"), rs.getString("electricity_note"),
                        rs.getString("safety_note"), rs.getString("food_note"),
                        rs.getString("climate_note"), rs.getString("transport_note"),
                        rs.getString("travel_alert_note"));
                cities.put(city.getId(), city);
            }
        }
    }

    public List<City> searchCities(String keyword) {
        List<City> results = new ArrayList<>();
        for (City city : cities.values()) {
            if (city.getName().contains(keyword)) results.add(city);
        }
        results.sort(new CityIdComparator());
        return results;
    }

    private static class CityIdComparator implements Comparator<City> {
        @Override
        public int compare(City first, City second) {
            return Integer.compare(first.getId(), second.getId());
        }
    }

    public String getCityName(int cityId) {
        City city = cities.get(cityId);
        return city == null ? "도시 ID " + cityId : city.getName();
    }

    public String getCountryName(int cityId) {
        City city = cities.get(cityId);
        if (city == null) return "미확인";
        Country country = countries.get(city.getCountryId());
        return country == null ? "미확인" : country.getName();
    }

    // GUI에서 유의사항을 항목별로 표시하기 위한 조회 메서드.
    public Map<String, String> getCautionSections(int cityId) {
        City city = cities.get(cityId);
        if (city == null) return Collections.emptyMap();
        Country country = countries.get(city.getCountryId());
        if (country == null) return Collections.emptyMap();
        return country.getCautionSections(city);
    }

    public String getCautionText(int cityId) {
        City city = cities.get(cityId);
        if (city == null) return "해당 도시가 없습니다.\n";
        Country country = countries.get(city.getCountryId());
        if (country == null) return "국가 정보를 찾을 수 없습니다.\n";
        return country.getCautionText(city);
    }

    public void showCautions(int cityId) {
        System.out.print(getCautionText(cityId));
    }
}
