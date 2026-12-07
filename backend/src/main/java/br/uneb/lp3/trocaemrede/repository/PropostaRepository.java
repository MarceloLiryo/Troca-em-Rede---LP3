package br.uneb.lp3.trocaemrede.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.uneb.lp3.trocaemrede.model.PropostaTroca;

public interface PropostaRepository extends JpaRepository<PropostaTroca, Long> {
}
