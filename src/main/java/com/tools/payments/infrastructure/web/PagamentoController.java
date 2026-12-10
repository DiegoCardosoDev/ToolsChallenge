package com.tools.payments.infrastructure.web;

import com.tools.payments.application.port.in.ConsultarPagamentoUseCase;
import com.tools.payments.application.port.in.CriarPagamentoUseCase;
import com.tools.payments.application.port.in.EstornarPagamentoUseCase;
import com.tools.payments.infrastructure.web.dto.PagamentoRequest;
import com.tools.payments.infrastructure.web.dto.PagamentoResponse;
import com.tools.payments.infrastructure.web.mapper.PagamentoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller REST responsável pelas operações de pagamento.
 *
 * <p>Expõe os endpoints de criação de pagamento, estorno, consulta por id e
 * listagem de todas as transações.</p>
 *
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/pagamentos")
@Tag(name = "Pagamentos", description = "Operações de pagamento, estorno e consulta")
public class PagamentoController {

    private static final Logger LOG = LoggerFactory.getLogger(PagamentoController.class);

    private final CriarPagamentoUseCase criarPagamentoUseCase;
    private final EstornarPagamentoUseCase estornarPagamentoUseCase;
    private final ConsultarPagamentoUseCase consultarPagamentoUseCase;
    private final PagamentoMapper pagamentoMapper;

    /**
     * Cria o controller.
     *
     * @param criarPagamentoUseCase     caso de uso de criação.
     * @param estornarPagamentoUseCase  caso de uso de estorno.
     * @param consultarPagamentoUseCase caso de uso de consulta.
     * @param pagamentoMapper           mapper entre DTO e domínio.
     */
    public PagamentoController(final CriarPagamentoUseCase criarPagamentoUseCase,
                               final EstornarPagamentoUseCase estornarPagamentoUseCase,
                               final ConsultarPagamentoUseCase consultarPagamentoUseCase,
                               final PagamentoMapper pagamentoMapper) {
        this.criarPagamentoUseCase = criarPagamentoUseCase;
        this.estornarPagamentoUseCase = estornarPagamentoUseCase;
        this.consultarPagamentoUseCase = consultarPagamentoUseCase;
        this.pagamentoMapper = pagamentoMapper;
    }

    /**
     * Cria um novo pagamento.
     *
     * @param request dados do pagamento.
     * @return o pagamento criado, com HTTP 201.
     */
    @PostMapping
    @Operation(summary = "Criar pagamento", description = "Cria e autoriza um novo pagamento.")
    public ResponseEntity<PagamentoResponse> criar(@Valid @RequestBody final PagamentoRequest request) {
        LOG.info("Recebida requisição de criação de pagamento. id={}", request.transacao().id());
        final var transacao = criarPagamentoUseCase.executar(pagamentoMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(pagamentoMapper.toResponse(transacao));
    }

    /**
     * Estorna um pagamento existente.
     *
     * @param id identificador da transação.
     * @return o pagamento estornado.
     */
    @PostMapping("/{id}/estorno")
    @Operation(summary = "Estornar pagamento", description = "Estorna (cancela) um pagamento autorizado.")
    public ResponseEntity<PagamentoResponse> estornar(@PathVariable final String id) {
        LOG.info("Recebida requisição de estorno. id={}", id);
        final var transacao = estornarPagamentoUseCase.executar(id);
        return ResponseEntity.ok(pagamentoMapper.toResponse(transacao));
    }

    /**
     * Consulta um pagamento pelo identificador.
     *
     * @param id identificador da transação.
     * @return o pagamento encontrado.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Consultar pagamento por id", description = "Retorna um pagamento pelo id.")
    public ResponseEntity<PagamentoResponse> consultarPorId(@PathVariable final String id) {
        LOG.info("Recebida requisição de consulta por id. id={}", id);
        final var transacao = consultarPagamentoUseCase.buscarPorId(id);
        return ResponseEntity.ok(pagamentoMapper.toResponse(transacao));
    }

    /**
     * Lista todos os pagamentos.
     *
     * @return lista de pagamentos; vazia caso não exista nenhum.
     */
    @GetMapping
    @Operation(summary = "Listar pagamentos", description = "Retorna todos os pagamentos.")
    public ResponseEntity<List<PagamentoResponse>> listarTodos() {
        LOG.info("Recebida requisição de listagem de pagamentos.");
        final List<PagamentoResponse> responses = consultarPagamentoUseCase.listarTodas().stream()
                .map(pagamentoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }
}
