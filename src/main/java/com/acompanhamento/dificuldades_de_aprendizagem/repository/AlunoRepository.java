package com.acompanhamento.dificuldades_de_aprendizagem.repository;




import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.acompanhamento.dificuldades_de_aprendizagem.model.Aluno;

import java.util.List;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {
    
    List<Aluno> findByTurmaIgnoreCase(String turma);

    @Query("SELECT DISTINCT a.turma FROM Aluno a WHERE a.turma IS NOT NULL ORDER BY a.turma")
    List<String> findDistinctTurmas();
}
