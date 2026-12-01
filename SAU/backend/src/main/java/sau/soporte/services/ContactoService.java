package sau.soporte.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sau.soporte.dto.Requests.ContactoRequest;
import sau.soporte.exception.RecursoNoEncontradoException;
import sau.soporte.exception.ValidacionException;
import sau.soporte.model.ContactoPersonal;
import sau.soporte.repository.ContactoPersonalRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class ContactoService{
    @Autowired
    private ContactoPersonalRepository contactoRepository;

    public List<ContactoPersonal> listar(String q){
        String texto = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return contactoRepository.findAll().stream()
                .filter(c -> texto.isEmpty() || c.getNombre().toLowerCase(Locale.ROOT).contains(texto) || c.getTelefono().contains(texto))
                .sorted(Comparator.comparing(ContactoPersonal::getNombre)).toList();
    }

    public ContactoPersonal crear(ContactoRequest r){
        return guardar(new ContactoPersonal(), r);
    }

    public ContactoPersonal actualizar(Long id, ContactoRequest r){
        var contacto = contactoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Contacto no encontrado"));
        return guardar(contacto, r);
    }

    private ContactoPersonal guardar(ContactoPersonal c, ContactoRequest r){
        if (r.nombre() == null || r.nombre().trim().length() < 2 || r.nombre().trim().length() > 80){
            throw new ValidacionException("El nombre debe tener entre 2 y 80 caracteres");
        }
        if (r.telefono() == null || !r.telefono().trim().matches("\\+?[0-9 ()-]{6,20}")){
            throw new ValidacionException("Ingresa un teléfono válido");
        }
        c.setNombre(r.nombre().trim());
        c.setTelefono(r.telefono().trim());
        return contactoRepository.save(c);
    }
}
