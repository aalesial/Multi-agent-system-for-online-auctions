package ro.licenta.multi_agent_auctions;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

//generare cereri HTTP si gestionare raspunsuri
@RestController
public class HelloController {

    @GetMapping("/hello")
// http://localhost:8080/hello
    public String hello() {
        return "Aplicatia functioneaza";
    }

}
