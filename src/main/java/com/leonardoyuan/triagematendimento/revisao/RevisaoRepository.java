package com.leonardoyuan.triagematendimento.revisao;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RevisaoRepository extends JpaRepository<Revisao, Long> {

	Optional<Revisao> findByMensagemId(Long mensagemId);

}
