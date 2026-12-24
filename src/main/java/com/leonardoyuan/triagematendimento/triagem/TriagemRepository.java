package com.leonardoyuan.triagematendimento.triagem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TriagemRepository extends JpaRepository<Triagem, Long> {

	Optional<Triagem> findByMensagemId(Long mensagemId);

}
