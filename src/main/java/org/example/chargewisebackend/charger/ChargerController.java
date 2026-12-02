package org.example.chargewisebackend.charger;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chargers")
public class ChargerController {
    private final ChargerRepository chargers;
    public ChargerController(ChargerRepository chargers) { this.chargers = chargers; }
    @GetMapping public List<Charger> list() { return chargers.findAll(); }
}
