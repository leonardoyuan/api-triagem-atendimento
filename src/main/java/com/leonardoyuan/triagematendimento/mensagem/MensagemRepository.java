package com.leonardoyuan.triagematendimento.mensagem;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {

	List<Mensagem> findTop50ByStatusOrderByCriadoEm(StatusMensagem status);

	/** Pendentes que já podem ser tentadas, da mais antiga para a mais nova. */
	List<Mensagem> findTop10ByStatusAndProximaTentativaEmLessThanEqualOrderByProximaTentativaEm(
			StatusMensagem status, Instant agora);

	/** Trava a linha até o fim da transação, para duas mudanças de status não se atropelarem. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT m FROM Mensagem m WHERE m.id = :id")
	Optional<Mensagem> buscarParaAlterar(@Param("id") Long id);

}
