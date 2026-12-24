package com.leonardoyuan.triagematendimento.triagem;

import com.leonardoyuan.triagematendimento.mensagem.Mensagem;
import com.leonardoyuan.triagematendimento.mensagem.MensagemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** De tempos em tempos, classifica as mensagens que ainda estão pendentes. */
@Slf4j
@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(TriagemProperties.class)
public class TriagemAutomatica {

	private final MensagemService mensagemService;
	private final TriagemService triagemService;
	private final TriagemProperties properties;

	@Scheduled(fixedDelayString = "${triagem.intervalo}")
	public void triarPendentes() {
		mensagemService.buscarProntasParaTriagem().forEach(this::triar);
	}

	/** O erro de uma mensagem não pode impedir a triagem das outras. */
	private void triar(Mensagem mensagem) {
		try {
			triagemService.triar(mensagem.getId());
		} catch (RuntimeException ex) {
			log.warn("Triagem da mensagem {} falhou ({}ª tentativa): {}", mensagem.getId(),
					mensagem.getTentativas() + 1, NestedExceptionUtils.getMostSpecificCause(ex).getMessage());
			mensagemService.registrarFalhaNaTriagem(
					mensagem.getId(), properties.maxTentativas(), properties.esperaInicial());
		}
	}

}
