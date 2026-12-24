package com.leonardoyuan.triagematendimento.revisao;

import com.leonardoyuan.triagematendimento.mensagem.MensagemService;
import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Prioridade;
import com.leonardoyuan.triagematendimento.triagem.Triagem;
import com.leonardoyuan.triagematendimento.triagem.TriagemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class RevisaoService {

	private final MensagemService mensagemService;
	private final TriagemRepository triagemRepository;
	private final RevisaoRepository revisaoRepository;

	/** Se dois atendentes revisarem ao mesmo tempo, vale o primeiro: o segundo recebe um erro. */
	@Transactional
	public Revisao revisar(Long mensagemId, RevisarMensagemRequest request) {
		mensagemService.marcarComoRevisada(mensagemId);
		Revisao revisao = triagemRepository.findByMensagemId(mensagemId)
				.map(sugestao -> aprovarOuCorrigir(sugestao, request))
				.orElseGet(() -> classificarDoZero(mensagemId, request));
		return revisaoRepository.save(revisao);
	}

	@Transactional(readOnly = true)
	public Revisao buscar(Long mensagemId) {
		mensagemService.buscar(mensagemId);
		return revisaoRepository.findByMensagemId(mensagemId)
				.orElseThrow(() -> new RevisaoNaoEncontradaException(mensagemId));
	}

	private Revisao aprovarOuCorrigir(Triagem sugestao, RevisarMensagemRequest request) {
		Categoria categoria = request.categoria() != null ? request.categoria() : sugestao.getCategoria();
		Prioridade prioridade = request.prioridade() != null ? request.prioridade() : sugestao.getPrioridade();
		String resposta = request.resposta() != null ? request.resposta() : sugestao.getRespostaSugerida();

		boolean igualASugestao = categoria == sugestao.getCategoria()
				&& prioridade == sugestao.getPrioridade()
				&& resposta.equals(sugestao.getRespostaSugerida());

		return new Revisao(sugestao.getMensagemId(), request.atendente(), categoria, prioridade, resposta,
				igualASugestao ? ResultadoRevisao.APROVADA : ResultadoRevisao.CORRIGIDA);
	}

	private Revisao classificarDoZero(Long mensagemId, RevisarMensagemRequest request) {
		Map<String, String> erros = new TreeMap<>();
		if (request.categoria() == null) {
			erros.put("categoria", "é obrigatório");
		}
		if (request.prioridade() == null) {
			erros.put("prioridade", "é obrigatório");
		}
		if (request.resposta() == null) {
			erros.put("resposta", "é obrigatório");
		}
		if (!erros.isEmpty()) {
			throw new RevisaoIncompletaException(erros);
		}
		return new Revisao(mensagemId, request.atendente(), request.categoria(), request.prioridade(),
				request.resposta(), ResultadoRevisao.MANUAL);
	}

}
