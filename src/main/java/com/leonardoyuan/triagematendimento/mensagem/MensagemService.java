package com.leonardoyuan.triagematendimento.mensagem;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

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

	@Transactional(readOnly = true)
	public List<Mensagem> listar(StatusMensagem status) {
		return mensagemRepository.findTop50ByStatusOrderByCriadoEm(status);
	}

	@Transactional(readOnly = true)
	public List<Mensagem> buscarProntasParaTriagem() {
		return mensagemRepository.findTop10ByStatusAndProximaTentativaEmLessThanEqualOrderByProximaTentativaEm(
				StatusMensagem.PENDENTE, Instant.now());
	}

	@Transactional
	public void marcarComoTriada(Long id) {
		buscarParaAlterar(id).marcarComoTriada();
	}

	@Transactional
	public void marcarComoRevisada(Long id) {
		buscarParaAlterar(id).marcarComoRevisada();
	}

	@Transactional
	public void registrarFalhaNaTriagem(Long id, int maxTentativas, Duration esperaInicial) {
		buscarParaAlterar(id).registrarFalha(maxTentativas, esperaInicial);
	}

	private Mensagem buscarParaAlterar(Long id) {
		return mensagemRepository.buscarParaAlterar(id)
				.orElseThrow(() -> new MensagemNaoEncontradaException(id));
	}

}
