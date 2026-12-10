package com.tools.payments.infrastructure.web;

import com.tools.payments.application.port.in.ConsultarPagamentoUseCase;
import com.tools.payments.application.port.in.CriarPagamentoUseCase;
import com.tools.payments.application.port.in.EstornarPagamentoUseCase;
import com.tools.payments.domain.exception.TransacaoNaoEncontradaException;
import com.tools.payments.infrastructure.web.mapper.PagamentoMapper;
import com.tools.payments.support.TransacaoFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PagamentoController.class)
@Import(PagamentoMapper.class)
class PagamentoControllerTest {

    private static final String PAGAMENTO_VALIDO = """
            {
              "transacao": {
                "cartao": "4444********1234",
                "id": "100023568900001",
                "descricao": {
                  "valor": "500.50",
                  "dataHora": "01/05/2021 18:30:00",
                  "estabelecimento": "PetShop Mundo cão"
                },
                "formaPagamento": { "tipo": "AVISTA", "parcelas": "1" }
              }
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CriarPagamentoUseCase criarPagamentoUseCase;

    @MockBean
    private EstornarPagamentoUseCase estornarPagamentoUseCase;

    @MockBean
    private ConsultarPagamentoUseCase consultarPagamentoUseCase;

    @Test
    void deveCriarPagamentoERetornar201() throws Exception {
        when(criarPagamentoUseCase.executar(any())).thenReturn(TransacaoFixture.autorizada("100023568900001"));

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PAGAMENTO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.id").value("100023568900001"))
                .andExpect(jsonPath("$.transacao.descricao.status").value("AUTORIZADO"))
                .andExpect(jsonPath("$.transacao.descricao.valor").value("500.50"));
    }

    @Test
    void deveRetornar400QuandoDadosInvalidos() throws Exception {
        final String invalido = """
                { "transacao": { "cartao": "1234", "id": "abc" } }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos").isArray());
    }

    @Test
    void deveConsultarPorIdERetornar200() throws Exception {
        when(consultarPagamentoUseCase.buscarPorId("100023568900001"))
                .thenReturn(TransacaoFixture.autorizada("100023568900001"));

        mockMvc.perform(get("/api/pagamentos/100023568900001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.id").value("100023568900001"));
    }

    @Test
    void deveRetornar404QuandoNaoEncontrado() throws Exception {
        when(consultarPagamentoUseCase.buscarPorId("999"))
                .thenThrow(new TransacaoNaoEncontradaException("999"));

        mockMvc.perform(get("/api/pagamentos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deveListarTodosERetornar200() throws Exception {
        when(consultarPagamentoUseCase.listarTodas())
                .thenReturn(List.of(TransacaoFixture.autorizada("100"), TransacaoFixture.cancelada("200")));

        mockMvc.perform(get("/api/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void deveEstornarERetornar200() throws Exception {
        when(estornarPagamentoUseCase.executar("100023568900001"))
                .thenReturn(TransacaoFixture.cancelada("100023568900001"));

        mockMvc.perform(post("/api/pagamentos/100023568900001/estorno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.descricao.status").value("CANCELADO"));
    }

    @Test
    void deveAceitarIdNaoNumerico() throws Exception {
        when(criarPagamentoUseCase.executar(any())).thenReturn(TransacaoFixture.autorizada("uuid-abc-123"));
        final String comIdTexto = """
                {
                  "transacao": {
                    "cartao": "4444********1234",
                    "id": "uuid-abc-123",
                    "descricao": {
                      "valor": "10.00",
                      "dataHora": "01/05/2021 18:30:00",
                      "estabelecimento": "PetShop"
                    },
                    "formaPagamento": { "tipo": "AVISTA", "parcelas": "1" }
                  }
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comIdTexto))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.id").value("uuid-abc-123"));
    }

    @Test
    void deveRetornar415QuandoContentTypeNaoSuportado() throws Exception {
        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("texto qualquer"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }
}
