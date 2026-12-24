package com.leonardoyuan.triagematendimento.erro;

import com.leonardoyuan.triagematendimento.mensagem.MensagemNaoEncontradaException;
import com.leonardoyuan.triagematendimento.mensagem.StatusInvalidoException;
import com.leonardoyuan.triagematendimento.revisao.RevisaoIncompletaException;
import com.leonardoyuan.triagematendimento.revisao.RevisaoNaoEncontradaException;
import com.leonardoyuan.triagematendimento.triagem.ClassificacaoException;
import com.leonardoyuan.triagematendimento.triagem.TriagemNaoEncontradaException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.TreeMap;

/** Transforma exceções em respostas de erro no formato Problem Details (RFC 9457). */
@Slf4j
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

	@ExceptionHandler({MensagemNaoEncontradaException.class, TriagemNaoEncontradaException.class,
			RevisaoNaoEncontradaException.class})
	ProblemDetail naoEncontrada(RuntimeException ex) {
		return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage());
	}

	@ExceptionHandler(StatusInvalidoException.class)
	ProblemDetail statusInvalido(StatusInvalidoException ex) {
		return problema(HttpStatus.CONFLICT, "Operação não permitida", ex.getMessage());
	}

	@ExceptionHandler(RevisaoIncompletaException.class)
	ProblemDetail revisaoIncompleta(RevisaoIncompletaException ex) {
		ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos", ex.getMessage());
		problema.setProperty("erros", ex.getErros());
		return problema;
	}

	@ExceptionHandler(ClassificacaoException.class)
	ProblemDetail falhaNaClassificacao(ClassificacaoException ex) {
		log.warn("Triagem falhou: {}", ex.getMessage(), ex.getCause());
		return problema(HttpStatus.SERVICE_UNAVAILABLE, "Triagem indisponível",
				"Não foi possível classificar a mensagem agora. Ela continua salva, tente de novo mais tarde.");
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
			MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

		Map<String, String> erros = new TreeMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(erro -> erros.putIfAbsent(erro.getField(), erro.getDefaultMessage()));

		ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
				"Um ou mais campos estão inválidos");
		problema.setProperty("erros", erros);
		return ResponseEntity.badRequest().body(problema);
	}

	private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
		problema.setTitle(titulo);
		return problema;
	}

}
