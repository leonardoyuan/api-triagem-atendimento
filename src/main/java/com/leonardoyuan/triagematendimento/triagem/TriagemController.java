package com.leonardoyuan.triagematendimento.triagem;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Triagem")
@RestController
@RequestMapping("/mensagens/{mensagemId}/triagem")
@RequiredArgsConstructor
public class TriagemController {

	private final TriagemService triagemService;

	@Operation(summary = "Classifica a mensagem com IA na hora, sem esperar a triagem automática",
			description = "Se a mensagem já foi classificada, devolve a triagem que já existe.")
	@ApiResponse(responseCode = "200", description = "Triagem da mensagem")
	@ApiResponse(responseCode = "404", description = "Mensagem não encontrada",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Mensagem já revisada por um atendente",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "503", description = "A IA falhou ou respondeu algo inválido",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@PostMapping
	public TriagemResponse triar(@PathVariable Long mensagemId) {
		return TriagemResponse.de(triagemService.triar(mensagemId));
	}

	@Operation(summary = "Consulta a triagem de uma mensagem")
	@ApiResponse(responseCode = "200", description = "Triagem encontrada")
	@ApiResponse(responseCode = "404", description = "Mensagem não existe ou ainda não tem triagem",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@GetMapping
	public TriagemResponse buscar(@PathVariable Long mensagemId) {
		return TriagemResponse.de(triagemService.buscar(mensagemId));
	}

}
