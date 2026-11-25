
package com.nexora.nexora.service;

import com.nexora.nexora.dto.ContaBancariaRequest;
import com.nexora.nexora.dto.ContaBancariaResponse;
import com.nexora.nexora.exception.RegraNegocioException;
import com.nexora.nexora.model.ContaBancaria;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.repository.ContaBancariaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContaBancariaService {

    private final ContaBancariaRepository contaBancariaRepository;

    public ContaBancariaService(
            ContaBancariaRepository contaBancariaRepository
    ) {
        this.contaBancariaRepository = contaBancariaRepository;
    }

    // 1. CADASTRAR CONTA BANCÁRIA

    @Transactional
    public ContaBancariaResponse cadastrar(
            ContaBancariaRequest request,
            Usuario usuario
    ) {

        if (usuario == null || usuario.getEmpresa() == null) {
            throw new RegraNegocioException(
                    "Usuário não possui empresa vinculada"
            );
        }

        if (request == null) {
            throw new RegraNegocioException(
                    "Os dados da conta bancária são obrigatórios"
            );
        }

        if (request.nome() == null || request.nome().isBlank()) {
            throw new RegraNegocioException(
                    "O nome da conta é obrigatório"
            );
        }

        if (request.banco() == null || request.banco().isBlank()) {
            throw new RegraNegocioException(
                    "O banco é obrigatório"
            );
        }

        BigDecimal saldoInicial = request.saldoInicial();

        if (saldoInicial == null ||
                saldoInicial.compareTo(BigDecimal.ZERO) < 0) {

            throw new RegraNegocioException(
                    "O saldo inicial não pode ser negativo"
            );
        }

        if (saldoInicial.scale() > 2 ||
                saldoInicial.precision() - saldoInicial.scale() > 13) {

            throw new RegraNegocioException(
                    "Saldo inicial inválido"
            );
        }

        ContaBancaria conta = new ContaBancaria();

        conta.setNome(request.nome().trim());
        conta.setBanco(request.banco().trim());
        conta.setAgencia(request.agencia());
        conta.setNumeroConta(request.numeroConta());

        conta.setSaldoInicial(saldoInicial);
        conta.setDataCadastro(LocalDateTime.now());
        conta.setAtiva(true);
        conta.setEmpresa(usuario.getEmpresa());

        ContaBancaria contaSalva =
                contaBancariaRepository.save(conta);

        return toResponse(contaSalva);
    }

    // 2. LISTAR CONTAS DA EMPRESA

    @Transactional(readOnly = true)
    public List<ContaBancariaResponse> listar(
            Long empresaId
    ) {

        if (empresaId == null) {
            throw new RegraNegocioException(
                    "Empresa é obrigatória"
            );
        }

        return contaBancariaRepository
                .findByEmpresaIdOrderByIdDesc(empresaId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 3. BUSCAR CONTA POR ID

    @Transactional(readOnly = true)
    public ContaBancariaResponse buscarPorId(
            Long contaId,
            Long empresaId
    ) {

        if (contaId == null || empresaId == null) {
            throw new RegraNegocioException(
                    "Conta e empresa são obrigatórias"
            );
        }

        ContaBancaria conta = contaBancariaRepository
                .findByIdAndEmpresaId(contaId, empresaId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Conta bancária não encontrada"
                ));

        return toResponse(conta);
    }

    // 4. CONVERTER ENTIDADE PARA DTO

    private ContaBancariaResponse toResponse(
            ContaBancaria conta
    ) {

        return new ContaBancariaResponse(
                conta.getId(),
                conta.getNome(),
                conta.getBanco(),
                conta.getAgencia(),
                conta.getNumeroConta(),
                conta.getSaldoInicial(),
                conta.getDataCadastro(),
                conta.getAtiva(),
                conta.getEmpresa().getId()
        );
    }
}
