package sau.soporte.services;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import sau.soporte.exception.ValidacionException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class EvidenciaService{
    private static final Set<String> FORMATOS = Set.of("jpg", "jpeg", "png", "webp", "avif", "heic", "heif", "dng", "raw", "cr2", "nef", "arw");
    private final Path directorio = Path.of("evidencias").toAbsolutePath();

    public List<String> guardar(List<MultipartFile> fotos){
        if (fotos == null || fotos.isEmpty()) return List.of();
        if (fotos.size() > 5){
            throw new ValidacionException("Adjunta hasta cinco fotografías");
        }
        for (MultipartFile foto : fotos){
            String extension = StringUtils.getFilenameExtension(foto.getOriginalFilename());
            if (foto.isEmpty() || foto.getSize() > 10 * 1024 * 1024 || extension == null || !FORMATOS.contains(extension.toLowerCase(Locale.ROOT))){
                throw new ValidacionException("La fotografía debe tener un formato admitido y pesar hasta 10 MB");
            }
        }
        List<String> rutas = new ArrayList<>();
        try{
            Files.createDirectories(directorio);
            for (MultipartFile foto : fotos){
                String nombre = UUID.randomUUID() + "." + StringUtils.getFilenameExtension(foto.getOriginalFilename()).toLowerCase(Locale.ROOT);
                try (var contenido = foto.getInputStream()){
                    Files.copy(contenido, directorio.resolve(nombre));
                }
                rutas.add("/evidencias/" + nombre);
            }
            return rutas;
        }catch (IOException e){
            throw new IllegalStateException("No fue posible guardar la evidencia", e);
        }
    }
}
