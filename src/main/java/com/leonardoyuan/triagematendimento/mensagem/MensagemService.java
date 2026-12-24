package com.leonardoyuan.triagematendimento.mensagem;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MensagemService {

	private final MensagemRepository mensagemRepository;

	@Transactional
	public Mensagem receber(CriarMensagemRequest request) {
		return mensagemRepository.save(
				new Mensagem(request.nomeCliente(), request.emailCliente(), request.texto()));
	}

	@Transactional(readOnly = true)
	public Mensagem buscar(Long id) {
		return mensagemRepository.findById(id)
				.orElseThrow(() -> new MensagemNaoEncontradaException(id));
	}

}
