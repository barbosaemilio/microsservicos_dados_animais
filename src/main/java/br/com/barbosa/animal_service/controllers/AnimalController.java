package br.com.barbosa.animal_service.controllers;

import br.com.barbosa.animal_service.dto.FuncionarioResgateDTO;
import br.com.barbosa.animal_service.entidades.Animal;
import br.com.barbosa.animal_service.entidades.Especie;
import br.com.barbosa.animal_service.repositorios.AnimalRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@SuppressWarnings({"unused", "SpellCheckingInspection"})
@RestController
@RequestMapping("/animais")
public class AnimalController {

    private final AnimalRepository repository;

    public AnimalController(AnimalRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Animal> findAll(@RequestParam(required = false) Especie especie) {
        if (especie == null) {
            return repository.findAll();
        }
        return repository.findByEspecie(especie);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Animal create(@RequestBody Animal animal) {
        return repository.save(animal);
    }

    @GetMapping("/not-adopted")
    public List<Animal> findNotAdopted(@RequestParam(required = false) Especie especie) {
        if (especie == null) {
            return repository.findNotAdopted();
        }
        return repository.findByEspecieAndDataAdocaoIsNullOrderByDataEntradaDesc(especie);
    }

    @GetMapping("/adopted")
    public List<Animal> findAdopted(@RequestParam(required = false) Especie especie) {
        if (especie == null) {
            return repository.findAdopted();
        }
        return repository.findByEspecieAndDataAdocaoIsNotNull(especie);
    }

    @GetMapping("/resgates-por-funcionario")
    public List<FuncionarioResgateDTO> countResgatesPorFuncionario(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {

        if (inicio.isAfter(fim)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data de início não pode ser posterior à data de fim.");
        }
        if (fim.isAfter(inicio.plusYears(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O intervalo máximo entre as datas é de um ano.");
        }
        return repository.countResgatesPorFuncionario(inicio, fim);
    }
}