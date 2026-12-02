package org.example.chargewisebackend.charger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ChargerDataInitializer implements CommandLineRunner {
    private final ChargerRepository chargers;

    public ChargerDataInitializer(ChargerRepository chargers) {
        this.chargers = chargers;
    }

    @Override
    public void run(String... args) {
        List<Charger> seed = List.of(
                new Charger("ESB Energy — Russell Square (Taxi only)", "Russell Square, Bloomsbury, London WC1B 5EA", "Not listed", 50, 51.5221, -0.127543),
                new Charger("ESB Energy — Golden Lane", "Golden Lane, Islington, London EC1Y 0TG", "Not listed", 50, 51.52325, -0.095095),
                new Charger("ESB Energy — Southwark Street", "Southwark Street (east of Redcross Way), Southwark, London SE1 1HA", "Not listed", 50, 51.50472, -0.092493),
                new Charger("ESB Energy — Prince Consort Road", "Prince Consort Road, Westminster, London", "Not listed", 50, 51.49987, -0.1771635),
                new Charger("ESB Energy — Belgrave Place", "Belgrave Place, Westminster, London SW1X 8AJ", "Not listed", 50, 51.49714, -0.1520868),
                new Charger("ESB Energy — Eccleston Street", "Eccleston Street, Westminster, London SW1W 9DH", "Not listed", 50, 51.49627, -0.150339),
                new Charger("ESB Energy — Horseferry Road", "Horseferry Road, Westminster, London SW1P 2AF", "Not listed", 50, 51.49488, -0.1284368),
                new Charger("ESB Energy — Glass Yard", "Glass Yard, Woolwich High Street, London SE18 6DS", "Not listed", 50, 51.494, 0.06241),
                new Charger("ESB Energy — St James's Square", "St James's Square, Westminster, London SW1Y 4LH", "Not listed", 50, 51.50701, -0.1360642),
                new Charger("ESB Energy — Pall Mall", "Outside 21 Pall Mall, London SW1Y 5LU", "Not listed", 50, 51.50669, -0.1339002),
                new Charger("ESB Energy — Brook Street", "Brook Street, Hyde Park Estate, Westminster, London W2 2LZ", "Not listed", 50, 51.51254, -0.172412),
                new Charger("ESB Energy — Lupus Street", "Lupus Street, Westminster, London SW1V 3DZ", "Not listed", 50, 51.48846, -0.1365942),
                new Charger("ESB Energy — Windmill Row", "2-12 Windmill Row, Kennington, London SE11 5DW", "Not listed", 50, 51.4873, -0.111949),
                new Charger("ESB Energy — Limburg Road", "Limburg Road, Battersea Rise, Clapham, London SW11 1EQ", "Not listed", 50, 51.46098, -0.16626),
                new Charger("ESB Energy — Frogmore", "Frogmore, Wandsworth, London SW18 1HF", "Not listed", 50, 51.45893, -0.195435),
                new Charger("ESB Energy — South Woodford", "South Woodford Underground Station car park, George Lane, London E18 1JJ", "Not listed", 50, 51.59056, 0.026761),
                new Charger("ESB Energy — Market Place North", "49 The Market Place, Falldon Way, London NW11 6JT", "Not listed", 50, 51.58592, -0.181334),
                new Charger("ESB Energy — Market Place South", "20 The Market Place, Falldon Way, London NW11 6JJ", "Not listed", 50, 51.58572, -0.182869),
                new Charger("ESB Energy — Wanstead", "Wanstead Underground Station, The Green, London E11 2NT", "Not listed", 50, 51.57543, 0.028554),
                new Charger("ESB Energy — Osnaburgh Street", "Osnaburgh Street, Camden, London NW1 3UP", "Not listed", 50, 51.5249, -0.143177),
                new Charger("ESB Energy — Aberdeen Place", "Aberdeen Place, Westminster, London NW8 8JN", "Not listed", 50, 51.52524, -0.175674),
                new Charger("ESB Energy — Stamford Hill", "88 Stamford Hill, Cazenove, London N16 6XS", "Not listed", 50, 51.56725, -0.072898),
                new Charger("ESB Energy — Upper Clapton Road", "113 Upper Clapton Road, London E5 9BU", "Not listed", 50, 51.56462, -0.059948)
        );

        if (chargers.count() == 0) {
            chargers.saveAll(seed);
            return;
        }

        for (int index = 0; index < seed.size(); index++) {
            long id = index + 1L;
            chargers.findById(id).filter(existing -> existing.getName().startsWith("Ładowarka "))
                    .ifPresent(existing -> {
                        existing.updateDetails(seed.get((int) (existing.getId() - 1)));
                        chargers.save(existing);
                    });
        }

        Map<String, Charger> existingByName = new HashMap<>();
        chargers.findAll().forEach(existing -> {
            if (existing.getName().equals("ESB Energy — Russell Square")) {
                existing.updateDetails(seed.get(0));
                chargers.save(existing);
            }
            existingByName.put(existing.getName(), existing);
        });
        for (Charger charger : seed) {
            Charger existing = existingByName.get(charger.getName());
            if (existing == null) {
                chargers.save(charger);
            } else {
                existing.updateDetails(charger);
                chargers.save(existing);
            }
        }
    }
}
