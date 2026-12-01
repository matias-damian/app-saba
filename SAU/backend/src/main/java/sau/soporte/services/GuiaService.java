package sau.soporte.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sau.soporte.dto.Requests.GuiaRequest;
import sau.soporte.exception.RecursoNoEncontradoException;
import sau.soporte.exception.ValidacionException;
import sau.soporte.model.Guia;
import sau.soporte.repository.GuiaRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class GuiaService{

    @Autowired
    private GuiaRepository guiaRepository;


        public List<Guia> listar(String q){
        String texto = q == null ? "" : q.trim().toLowerCase();
        return guiaRepository.findAll().stream()
                .filter(g -> texto.isEmpty() || g.getTitulo().toLowerCase().contains(texto)
                        || textoPlano(g.getContenido()).toLowerCase().contains(texto))
                .sorted(Comparator.comparing(Guia::getFechaActualizacion).reversed())
                .toList();
    }

    public Guia buscar(Long id){
        Guia g = guiaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Guía no encontrada con id: " + id));
        return g;
    }

    public Guia crear(GuiaRequest r){
        Guia g = new Guia();
        aplicar(g, r);
        return guiaRepository.save(g);
    }

    public Guia actualizar(Long id, GuiaRequest r){
        Guia g = guiaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Guía no encontrada con id: " + id));
        aplicar(g, r);
        return guiaRepository.save(g);
    }

    @Transactional
    public void eliminar(Long id){
        if (!guiaRepository.existsById(id)){
            throw new RecursoNoEncontradoException("Guía no encontrada con id: " + id);
        }
        guiaRepository.deleteById(id);
    }

    private void aplicar(Guia g, GuiaRequest r){
        if (r == null || r.titulo() == null || r.titulo().trim().length() < 3){
            throw new ValidacionException("El título es obligatorio (mínimo 3 caracteres)");
        }
        if (r.titulo().length() > 120){
            throw new ValidacionException("El título no puede superar los 120 caracteres");
        }
        if (r.contenido() == null || textoPlano(r.contenido()).isBlank()){
            throw new ValidacionException("El contenido es obligatorio");
        }
        if (r.contenido().length() > 20000){
            throw new ValidacionException("El contenido es demasiado largo (máximo 20000 caracteres)");
        }
        g.setTitulo(r.titulo().trim());
        g.setContenido(limpiarHtml(r.contenido()));
        g.setFechaActualizacion(LocalDateTime.now());
    }

    private String textoPlano(String html){
        return html == null ? "" : html.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
    }

        private String limpiarHtml(String html){
        return html
                .replaceAll("(?is)<\\s*(script|style|iframe|object|embed)[^>]*>.*?<\\s*/\\s*\\1\\s*>", "")
                .replaceAll("(?is)<\\s*(script|style|iframe|object|embed)[^>]*>", "")
                .replaceAll("(?i)\\son\\w+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)", "")
                .replaceAll("(?i)javascript:", "");
    }
}
