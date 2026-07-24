package com.europassport.country;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CountrySeeder implements CommandLineRunner {

    private final CountryRepository countryRepository;

    public CountrySeeder(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Override
    public void run(String... args) {
        if (countryRepository.count() > 0) {
            return;
        }

        List<Country> countries = List.of(
                new Country("AL", "Albanie", "🇦🇱"),
                new Country("AD", "Andorre", "🇦🇩"),
                new Country("AT", "Autriche", "🇦🇹"),
                new Country("BY", "Biélorussie", "🇧🇾"),
                new Country("BE", "Belgique", "🇧🇪"),
                new Country("BA", "Bosnie-Herzégovine", "🇧🇦"),
                new Country("BG", "Bulgarie", "🇧🇬"),
                new Country("HR", "Croatie", "🇭🇷"),
                new Country("CZ", "Tchéquie", "🇨🇿"),
                new Country("DK", "Danemark", "🇩🇰"),
                new Country("EE", "Estonie", "🇪🇪"),
                new Country("FI", "Finlande", "🇫🇮"),
                new Country("FR", "France", "🇫🇷"),
                new Country("DE", "Allemagne", "🇩🇪"),
                new Country("GR", "Grèce", "🇬🇷"),
                new Country("HU", "Hongrie", "🇭🇺"),
                new Country("IS", "Islande", "🇮🇸"),
                new Country("IE", "Irlande", "🇮🇪"),
                new Country("IT", "Italie", "🇮🇹"),
                new Country("LV", "Lettonie", "🇱🇻"),
                new Country("LI", "Liechtenstein", "🇱🇮"),
                new Country("LT", "Lituanie", "🇱🇹"),
                new Country("LU", "Luxembourg", "🇱🇺"),
                new Country("MT", "Malte", "🇲🇹"),
                new Country("MD", "Moldavie", "🇲🇩"),
                new Country("MC", "Monaco", "🇲🇨"),
                new Country("ME", "Monténégro", "🇲🇪"),
                new Country("NL", "Pays-Bas", "🇳🇱"),
                new Country("MK", "Macédoine du Nord", "🇲🇰"),
                new Country("NO", "Norvège", "🇳🇴"),
                new Country("PL", "Pologne", "🇵🇱"),
                new Country("PT", "Portugal", "🇵🇹"),
                new Country("RO", "Roumanie", "🇷🇴"),
                new Country("RU", "Russie", "🇷🇺"),
                new Country("SM", "Saint-Marin", "🇸🇲"),
                new Country("RS", "Serbie", "🇷🇸"),
                new Country("SK", "Slovaquie", "🇸🇰"),
                new Country("SI", "Slovénie", "🇸🇮"),
                new Country("ES", "Espagne", "🇪🇸"),
                new Country("SE", "Suède", "🇸🇪"),
                new Country("CH", "Suisse", "🇨🇭"),
                new Country("UA", "Ukraine", "🇺🇦"),
                new Country("GB", "Royaume-Uni", "🇬🇧"),
                new Country("VA", "Vatican", "🇻🇦")
        );

        countryRepository.saveAll(countries);
    }
}
