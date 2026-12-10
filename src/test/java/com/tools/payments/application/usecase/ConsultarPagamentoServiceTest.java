package com.tools.payments.application.usecase;

import com.tools.payments.domain.exception.TransacaoNaoEncontradaException;
import com.tools.payments.domain.model.Transacao;
import com.tools.payments.domain.port.TransacaoRepository;
import com.tools.payments.support.TransacaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarPagamentoServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;

    @InjectMocks
    private ConsultarPagamentoService service;

    @Test
    void deveBuscarPorId() {
        final Transacao transacao = TransacaoFixture.autorizada("100");
        when(transacaoRepository.buscarPorId("100")).thenReturn(Optional.of(transacao));

        assertThat(service.buscarPorId("100")).isEqualTo(transacao);
    }

    @Test
    void deveFalharQuandoIdNaoExistir() {
        when(transacaoRepository.buscarPorId("999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId("999"))
                .isInstanceOf(TransacaoNaoEncontradaException.class);
    }

    @Test
    void deveListarTodas() {
        final List<Transacao> transacoes = List.of(
                TransacaoFixture.autorizada("100"),
                TransacaoFixture.cancelada("200"));
        when(transacaoRepository.listarTodas()).thenReturn(transacoes);

        assertThat(service.listarTodas()).hasSize(2);
    }
}
