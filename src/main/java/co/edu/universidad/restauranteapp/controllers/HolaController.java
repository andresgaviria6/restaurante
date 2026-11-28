package co.edu.universidad.restauranteapp.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HolaController {
    @GetMapping("/hola")
    public String Saludar(){
            return "Hola Mundo - mi Primer Apí con Sprint boot";
    }
}

