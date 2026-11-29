package co.edu.universidad.restauranteapp.services;

import co.edu.universidad.restauranteapp.models.ConfiguracionSistema;
import co.edu.universidad.restauranteapp.repositories.ConfiguracionSistemaRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class AccesoService {
    private static final int ITERACIONES = 160_000;
    private final ConfiguracionSistemaRepository repository;
    private final SecureRandom random = new SecureRandom();

    public AccesoService(ConfiguracionSistemaRepository repository) { this.repository = repository; }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void inicializarClaves() {
        if (!repository.existsById("clave_admin")) repository.save(new ConfiguracionSistema("clave_admin", cifrar("admin")));
        if (!repository.existsById("clave_bodega")) repository.save(new ConfiguracionSistema("clave_bodega", cifrar("bodega")));
    }

    public boolean validar(String area, String clave) {
        String key = clave(area);
        return repository.findById(key).map(config -> verificar(clave, config.getValor())).orElse(false);
    }

    @Transactional
    public void cambiar(String area, String nuevaClave) {
        String key = clave(area);
        ConfiguracionSistema config = repository.findById(key).orElseGet(() -> new ConfiguracionSistema(key, cifrar(nuevaClave)));
        config.setValor(cifrar(nuevaClave));
        repository.save(config);
    }

    private String clave(String area) {
        return switch (area) {
            case "administracion" -> "clave_admin";
            case "bodega" -> "clave_bodega";
            default -> throw new IllegalArgumentException("Área no válida.");
        };
    }

    private String cifrar(String password) {
        byte[] salt = new byte[16]; random.nextBytes(salt);
        byte[] hash = derivar(password, salt, ITERACIONES);
        return "pbkdf2$" + ITERACIONES + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(hash);
    }

    private boolean verificar(String password, String almacenado) {
        if (password == null) return false;
        try {
            String[] partes = almacenado.split("\\$");
            if (partes.length != 4 || !partes[0].equals("pbkdf2")) return false;
            byte[] expected = Base64.getDecoder().decode(partes[3]);
            byte[] actual = derivar(password, Base64.getDecoder().decode(partes[2]), Integer.parseInt(partes[1]));
            return MessageDigest.isEqual(expected, actual);
        } catch (RuntimeException error) { return false; }
    }

    private byte[] derivar(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception error) { throw new IllegalStateException("No se pudo proteger la contraseña.", error); }
        finally { spec.clearPassword(); }
    }
}
