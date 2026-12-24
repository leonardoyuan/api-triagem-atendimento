package com.leonardoyuan.triagematendimento.triagem;

import com.leonardoyuan.triagematendimento.mensagem.Mensagem;
import com.leonardoyuan.triagematendimento.mensagem.MensagemService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class TriagemService {

	private final MensagemService mensagemService;
	private final TriagemRepository triagemRepository;
	private final ClassificadorDeMensagens classificador;
	private final TransactionTemplate transacao;

	/**
	 * Se a mensagem já tem triagem, devolve a que existe, sem chamar a IA de novo.
	 * Sem @Transactional de propósito: a IA pode demorar, e a conexão com o banco ficaria presa esperando.
	 */
	public Triagem triar(Long mensagemId) {
		Mensagem mensagem = mensagemService.buscar(mensagemId);
		return triagemRepository.findByMensagemId(mensagemId)
				.orElseGet(() -> classificarESalvar(mensagem));
	}

	public Triagem buscar(Long mensagemId) {
		mensagemService.buscar(mensagemId);
		return triagemRepository.findByMensagemId(mensagemId)
				.orElseThrow(() -> new TriagemNaoEncontradaException(mensagemId));
	}

	private Triagem classificarESalvar(Mensagem mensagem) {
		mensagem.garantirQueNaoFoiRevisada();
		// Só o texto vai para a IA: nome e e-mail do cliente não saem daqui
		Classificacao classificacao = classificador.classificar(mensagem.getTexto());
		try {
			// Salva a triagem e muda o status juntos: ou acontecem os dois, ou nenhum
			return transacao.execute(status -> {
				mensagemService.marcarComoTriada(mensagem.getId());
				return triagemRepository.save(new Triagem(mensagem.getId(), classificacao));
			});
		} catch (DataIntegrityViolationException ex) {
			// Outro pedido salvou a triagem dessa mensagem primeiro: fica valendo a dele
			return triagemRepository.findByMensagemId(mensagem.getId()).orElseThrow(() -> ex);
		}
	}

}
