package lk.ijse.gdse72.sentura_technology.service;

import lk.ijse.gdse72.sentura_technology.model.Country;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CountryService {

    private static final String API_URL = "https://restcountries.com/v3.1/all?fields=name,capital,region,population,flags";

    private List<Country> cachedCountries = new ArrayList<>();
    private long lastFetchTime = 0;

    // Return all countries (cached, refresh every 10 mins)
    public List<Country> getCountries() {
        if (System.currentTimeMillis() - lastFetchTime > 600_000) { // 10 mins
            fetchCountries();
        }
        return cachedCountries;
    }

    // Fetch from API and map to Country model
    private void fetchCountries() {

        RestTemplate restTemplate = new RestTemplate();

        List<Map<String, Object>> response =
                Arrays.asList(restTemplate.getForObject(API_URL, Map[].class));

        cachedCountries = response.stream().map(data -> {

            Country c = new Country();

            // Name
            Map name = (Map) data.get("name");
            c.setName(name != null && name.get("common") != null ? name.get("common").toString() : "N/A");

            // Capital (check for null or empty)
            List capitals = (List) data.get("capital");
            if (capitals != null && !capitals.isEmpty()) {
                c.setCapital(capitals.get(0).toString());
            } else {
                c.setCapital("N/A");
            }

            // Region
            c.setRegion(data.get("region") != null ? data.get("region").toString() : "N/A");

            // Population
            Object pop = data.get("population");
            c.setPopulation(pop != null ? Long.parseLong(pop.toString()) : 0);

            // Flag
            Map flags = (Map) data.get("flags");
            c.setFlag(flags != null && flags.get("png") != null ? flags.get("png").toString() : "");

            return c;

        }).collect(Collectors.toList());

        lastFetchTime = System.currentTimeMillis();
    }

    // Search countries by name
    public List<Country> search(String keyword) {
        return getCountries().stream()
                .filter(c -> c.getName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }
}