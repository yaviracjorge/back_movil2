package com.proyecto.back_movil2.controller;

import com.proyecto.back_movil2.model.entities.Place;
import com.proyecto.back_movil2.services.PlaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/places")
@RequiredArgsConstructor
public class PlaceController {
    private final PlaceService placeService;

    @PostMapping("/create")
    public ResponseEntity<Place> createPlace(@RequestBody Place place){
        return ResponseEntity.ok(placeService.createPlace(place));
    }

    @GetMapping("/show")
    public List<Place> showAllPlaces(){
        return placeService.showAllPlaces();
    }
    @GetMapping("/{namePhoto}")
    public ResponseEntity<Resource> getPhoto(@PathVariable String namePhoto) {
        Resource foto = placeService.getPhoto(namePhoto);
        if (foto.exists() && foto.isReadable()) {
            // SI EXISTE: La enviamos con estado OK (200) y el cuerpo de la foto
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, "image/jpeg") // <--- La etiqueta para el navegador
                    .body(foto);
        } else {
            // NO EXISTE: Enviamos error 404
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Place> updatePlace(@PathVariable Integer id, @RequestBody Place place){
        Optional<Place> placeOptional = placeService.updatePlace(place,id);
        if(placeOptional.isPresent()){
            return ResponseEntity.ok(placeOptional.orElseThrow());
        }
        return ResponseEntity.notFound().build();
    }


    @DeleteMapping("/delete/{id}")
    public void delete(@PathVariable Integer id){
        placeService.delete(id);
    }
}
