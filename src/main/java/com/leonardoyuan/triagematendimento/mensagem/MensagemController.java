package com.leonardoyuan.triagematendimento.mensagem;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Tag(name = "Mensagens")
@RestController
@RequestMapping("/mensagens")
@RequiredArgsConstructor
public class MensagemController {

	private final MensagemService mensagemService;

	@Operation(summary = "Recebe uma mensagem de cliente",
			description = "A IA classifica a mensagem sozinha, alguns segundos depois.")
	@ApiResponse(responseCode = "201", description = "Mensagem recebida")
	@ApiResponse(responseCode = "400", description = "Dados inválidos",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@PostMapping
	public ResponseEntity<MensagemResponse> receber(@Valid @RequestBody CriarMensagemRequest request) {
		Mensagem mensagem = mensagemService.receber(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(mensagem.getId())
				.toUri();
		return ResponseEntity.created(location).body(MensagemResponse.de(mensagem));
	}

	@Operation(summary = "Consulta uma mensagem")
	@ApiResponse(responseCode = "200", description = "Mensagem encontrada")
	@ApiResponse(responseCode = "404", description = "Mensagem não encontrada",
			content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@GetMapping("/{id}")
	public MensagemResponse buscar(@PathVariable Long id) {
		return MensagemResponse.de(mensagemService.buscar(id));
	}

	@Operation(summary = "Lista as 50 mensagens mais antigas de um status",
			description = "Use TRIAGEM_MANUAL para ver as que a IA não conseguiu classificar.")
	@ApiResponse(responseCode = "200", description = "Lista de mensagens")
	@GetMapping
	public List<MensagemResponse> listar(@RequestParam StatusMensagem status) {
		return mensagemService.listar(status).stream().map(MensagemResponse::de).toList();
	}

}
