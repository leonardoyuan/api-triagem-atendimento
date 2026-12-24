package com.leonardoyuan.triagematendimento.revisao;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Revisão")
@RestController
@RequestMapping("/mensagens/{mensagemId}/revisao")
@RequiredArgsConstructor
public class RevisaoController {

	private final RevisaoService revisaoService;

	@Operation(summary = "Aprova ou corrige a sugestão da IA",
			description = "Para aprovar, envie só o atendente. Para corrigir, envie também o que mudou. "
					+ "Em TRIAGEM_MANUAL, todos os campos são obrigatórios.")
	@ApiResponse(responseCode = "201", description = "Revisão salva")
	@ApiResponse(responseCode = "400", description = "Dados inválidos",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "Mensagem não encontrada",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Mensagem ainda sem triagem ou já revisada",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public RevisaoResponse revisar(@PathVariable Long mensagemId, @Valid @RequestBody RevisarMensagemRequest request) {
		return RevisaoResponse.de(revisaoService.revisar(mensagemId, request));
	}

	@Operation(summary = "Consulta a revisão de uma mensagem")
	@ApiResponse(responseCode = "200", description = "Revisão encontrada")
	@ApiResponse(responseCode = "404", description = "Mensagem não existe ou ainda não foi revisada",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@GetMapping
	public RevisaoResponse buscar(@PathVariable Long mensagemId) {
		return RevisaoResponse.de(revisaoService.buscar(mensagemId));
	}

}
