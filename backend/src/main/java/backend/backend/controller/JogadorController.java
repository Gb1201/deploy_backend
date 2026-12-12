package backend.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.backend.util.JogadoresFlamengo;

import java.util.List;

@RestController
@RequestMapping("/api/jogadores")
@CrossOrigin(origins = "*")
public class JogadorController {

    /** Lista de opcoes validas para o palpite de artilheiros (elenco + "Gol contra"). */
    @GetMapping
    public ResponseEntity<List<String>> listar() {
        return ResponseEntity.ok(JogadoresFlamengo.opcoes());
    }
}