package br.com.barbosa.animal_service.repositorios;

import br.com.barbosa.animal_service.dto.FuncionarioResgateDTO;
import br.com.barbosa.animal_service.entidades.Animal;
import br.com.barbosa.animal_service.entidades.Especie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Integer> {

    @Query("SELECT a FROM Animal a WHERE a.dataAdocao IS NULL ORDER BY a.dataEntrada DESC")
    List<Animal> findNotAdopted();

    @Query("SELECT a FROM Animal a WHERE a.dataAdocao IS NOT NULL")
    List<Animal> findAdopted();

    List<Animal> findByEspecie(Especie especie);

    List<Animal> findByEspecieAndDataAdocaoIsNullOrderByDataEntradaDesc(Especie especie);

    List<Animal> findByEspecieAndDataAdocaoIsNotNull(Especie especie);

    @Query("""
            SELECT new br.com.barbosa.animal_service.dto.FuncionarioResgateDTO(a.nomeRecebedor, COUNT(a))
            FROM Animal a
            WHERE a.dataEntrada BETWEEN :inicio AND :fim
            GROUP BY a.nomeRecebedor
            ORDER BY COUNT(a) DESC, a.nomeRecebedor ASC
            """)
    List<FuncionarioResgateDTO> countResgatesPorFuncionario(@Param("inicio") LocalDate inicio,
                                                            @Param("fim") LocalDate fim);
}