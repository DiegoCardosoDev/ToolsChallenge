package com.tools.payments.application.usecase;

import com.tools.payments.domain.enums.StatusTransacao;
import com.tools.payments.domain.exception.TransacaoNaoEncontradaException;
import com.tools.payments.domain.model.Transacao;
import com.tools.payments.domain.port.TransacaoRepository;
import com.tools.payments.support.TransacaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstornarPagamentoServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;

    @InjectMocks
    private EstornarPagamentoService service;

    @Test
    void deveEstornarPagamentoAutorizado() {
        final Transacao transacao = TransacaoFixture.autorizada("100");
        when(transacaoRepository.buscarPorId("100")).thenReturn(Optional.of(transacao));
        when(transacaoRepository.salvar(any(Transacao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final Transacao resultado = service.executar("100");

        assertThat(resultado.getDescricao().getStatus()).isEqualTo(StatusTransacao.CANCELADO);
    }

    @Test
    void deveFalharQuandoTransacaoNaoExistir() {
        when(transacaoRepository.buscarPorId("999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.executar("999"))
                .isInstanceOf(TransacaoNaoEncontradaException.class);
    }
}
