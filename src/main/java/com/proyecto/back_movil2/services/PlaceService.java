package com.proyecto.back_movil2.services;

import com.proyecto.back_movil2.model.entities.Place;
import com.proyecto.back_movil2.repositories.PlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlaceService {
    private final PlaceRepository placeRepository;

    private final String CARPETA_IMAGENES = "C:/Users/jo/OneDrive/Escritorio/Instituto/Deberes instituto/4 Smestre/Backend/Imagenes/";

    public Place createPlace(Place place) {
        try {
            // VERIFICACIÓN: Solo intentamos guardar si viene una foto
            if (place.getPicture() != null && !place.getPicture().isEmpty()) {

                String base64String = place.getPicture();

                // 2. LIMPIEZA: El frontend suele mandar "data:image/jpeg;base64,..."
                // Necesitamos quitar esa cabecera para quedarnos solo con el código
                String[] partes = base64String.split(",");
                String imagenRealBase64;

                if (partes.length > 1) {
                    imagenRealBase64 = partes[1]; // Tomamos lo que está después de la coma
                } else {
                    imagenRealBase64 = partes[0]; // Por si acaso mandan sin cabecera
                }

                // 3. DECODIFICACIÓN: Convertir texto a bytes (imagen real)
                byte[] imageBytes = Base64.getDecoder().decode(imagenRealBase64);

                // 4. NOMBRE ÚNICO: Generamos un nombre al azar para no repetir
                // Ejemplo: "a1b2-c3d4-foto.jpg"
                String nombreArchivo = UUID.randomUUID().toString() + ".jpg";

                // 5. GUARDADO EN DISCO: Escribimos los bytes en la carpeta
                // Ruta final: "C:/imagenes_turismo/a1b2-c3d4-foto.jpg"
                String rutaCompleta = CARPETA_IMAGENES + nombreArchivo;

                try (OutputStream stream = new FileOutputStream(rutaCompleta)) {
                    stream.write(imageBytes);
                }

                // 6. ACTUALIZAR ENTIDAD: Ya no guardamos el Base64 gigante,
                // guardamos la RUTA donde quedó el archivo.
                place.setPicture(rutaCompleta);
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Opcional: Podrías lanzar una excepción personalizada si falla la imagen
        }

        // 7. FINAL: Guardamos el lugar en la BD con la ruta corta
        return placeRepository.save(place);
    }

    public List<Place> showAllPlaces(){
        return placeRepository.findAll();
    }

    public void delete(Integer id){
        placeRepository.deleteById(id);
    }

    public Optional<Place> updatePlace(Place place, Integer id){
        return placeRepository.findById(id).map(existingPlace -> {
            existingPlace.setTypePlace(place.getTypePlace());
            existingPlace.setName(place.getName());
            existingPlace.setDescription(place.getDescription());
            existingPlace.setProvincia(place.getProvincia());
            existingPlace.setCity(place.getCity());
            existingPlace.setPicture(place.getPicture());
            existingPlace.setLatud(place.getLatud());
            existingPlace.setLngtud(place.getLngtud());
            existingPlace.setPrice(place.getPrice());
            if (place.getPicture() != null && !place.getPicture().startsWith("http")) {
                try {
                    // --- INICIO: COPIA DE LA LÓGICA DE GUARDADO ---
                    String base64String = place.getPicture();
                    String[] partes = base64String.split(",");
                    String imagenRealBase64;

                    if (partes.length > 1) {
                        imagenRealBase64 = partes[1];
                    } else {
                        imagenRealBase64 = partes[0];
                    }

                    byte[] imageBytes = Base64.getDecoder().decode(imagenRealBase64);
                    String nombreArchivo = UUID.randomUUID().toString() + ".jpg";

                    // Asegurar carpeta
                    File carpeta = new File(CARPETA_IMAGENES);
                    if (!carpeta.exists()) {
                        carpeta.mkdirs();
                    }

                    String rutaCompleta = CARPETA_IMAGENES + nombreArchivo;

                    try (OutputStream stream = new FileOutputStream(rutaCompleta)) {
                        stream.write(imageBytes);
                        // Si se guardó bien, actualizamos la ruta en la entidad
                        existingPlace.setPicture(rutaCompleta);
                    }
                    // --- FIN: COPIA DE LA LÓGICA DE GUARDADO ---

                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException("Error al actualizar la imagen");
                }
            }
            return placeRepository.save(existingPlace);
        });
    }

    public Resource getPhoto(String namePhoto) {
        try {
            Path route = Paths.get(CARPETA_IMAGENES + namePhoto);
            URI uri = route.toUri();
            return new UrlResource(uri);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error al cargar la ruta de la imagen", e);
        }
    }
}
