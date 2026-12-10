package com.tools.payments.application.usecase;

import com.tools.payments.application.command.CriarPagamentoCommand;
import com.tools.payments.application.port.GeradorAutorizacao;
import com.tools.payments.domain.enums.StatusTransacao;
import com.tools.payments.domain.enums.TipoPagamento;
import com.tools.payments.domain.exception.TransacaoJaExistenteException;
import com.tools.payments.domain.model.Transacao;
import com.tools.payments.domain.port.TransacaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CriarPagamentoServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;

    @Mock
    private GeradorAutorizacao geradorAutorizacao;

    @InjectMocks
    private CriarPagamentoService service;

    private CriarPagamentoCommand command(final String id) {
        return new CriarPagamentoCommand(
                id,
                "4444********1234",
                new BigDecimal("500.50"),
                LocalDateTime.of(2021, 5, 1, 18, 30),
                "PetShop Mundo cão",
                TipoPagamento.AVISTA,
                "1");
    }

    @Test
    void deveCriarPagamentoAutorizado() {
        when(geradorAutorizacao.gerarNsu()).thenReturn("1234567890");
        when(geradorAutorizacao.gerarCodigoAutorizacao()).thenReturn("147258369");
        when(transacaoRepository.salvarSeAusente(any(Transacao.class))).thenReturn(true);

        final Transacao resultado = service.executar(command("100"));

        assertThat(resultado.getDescricao().getStatus()).isEqualTo(StatusTransacao.AUTORIZADO);
        assertThat(resultado.getDescricao().getNsu()).isEqualTo("1234567890");
        assertThat(resultado.getDescricao().getCodigoAutorizacao()).isEqualTo("147258369");
        assertThat(resultado.getId()).isEqualTo("100");
        verify(transacaoRepository).salvarSeAusente(any(Transacao.class));
    }

    @Test
    void deveFalharQuandoIdJaExistir() {
        when(geradorAutorizacao.gerarNsu()).thenReturn("1234567890");
        when(geradorAutorizacao.gerarCodigoAutorizacao()).thenReturn("147258369");
        when(transacaoRepository.salvarSeAusente(any(Transacao.class))).thenReturn(false);

        assertThatThrownBy(() -> service.executar(command("100")))
                .isInstanceOf(TransacaoJaExistenteException.class);

        verify(transacaoRepository).salvarSeAusente(any(Transacao.class));
    }
}
