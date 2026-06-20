package pl.indianbartonka.pilist;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import pl.indianbartonka.util.FileUtil;
import pl.indianbartonka.util.http.UserAgent;
import pl.indianbartonka.util.http.connection.Connection;
import pl.indianbartonka.util.http.connection.request.Request;

public final class PiHoleList {

    public static List<String> BLOCKED_LIST = List.of(
            "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts",
            "https://raw.githubusercontent.com/IndianBartonka/IndianBartonka/refs/heads/main/pi%20hole/adds.txt",
            "https://raw.githubusercontent.com/PolishFiltersTeam/KADhosts/master/KADhosts.txt",
            "https://adaway.org/hosts.txt",
            "https://v.firebog.net/hosts/static/w3kbl.txt",
            "https://raw.githubusercontent.com/FiltersHeroes/KAD/master/sections/podejrzane_inne_oszustwa.txt",
            "https://v.firebog.net/hosts/AdguardDNS.txt",
            "https://v.firebog.net/hosts/Easyprivacy.txt",
            "https://v.firebog.net/hosts/Prigent-Ads.txt",
            "https://raw.githubusercontent.com/anudeepND/blacklist/master/adservers.txt",
            "https://raw.githubusercontent.com/r0xd4n3t/pihole-adblock-lists/main/pihole_adlists.txt",
            "https://raw.githubusercontent.com/r0xd4n3t/pihole-adblock-lists/refs/heads/main/pihole_adlists.txt",
            "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/adblock/pro.plus.txt",
            "",
            ""
    );

    public static Set<String> lines = new LinkedHashSet<>();
    public static List<String> allLines = new ArrayList<>();

    public static void main(final String[] args) {

        for (final String url : BLOCKED_LIST) {
            if (!url.contains("http")) continue;

            final Request request = new Request().builder()
                    .setUrl(url)
                    .setUserAgent(UserAgent.randomUserAgent())
                    .GET()
                    .build();

            try (final Connection connection = new Connection(request)) {
                if (connection.isSuccessful()) {
                    System.out.println();
                    System.out.println();

                    final InputStream inputStream = connection.getInputStream();

                    if (inputStream == null){
                        System.out.println("Strona nie zwróciła danych");
                        continue;
                    }

                    try (final BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                        System.out.println("Czytanie urlu: " + url);
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.contains("#")) continue;
                            lines.add(line);
                            allLines.add(line);
                        }

                        System.out.println("Preczytano: " + url);
                        System.out.println();
                    }

                } else {
                    System.out.println("Nie udało sie uzyskać listy z linku: " + url);
                }

            } catch (final IOException e) {
                System.out.println("Nie udało sie uzyskać listy z linku: " + url);
                e.printStackTrace();
            }
        }

        final File file = new File("BLOCKED_ADS.TXT");

        try {
            FileUtil.writeText(file, lines.stream().toList());
            System.out.println("Zapisano wszystkie listy");
            System.out.println("Ilość linij to: " + lines.size());
            System.out.println("Ilość wszystkich linij to: " + allLines.size());
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }


}