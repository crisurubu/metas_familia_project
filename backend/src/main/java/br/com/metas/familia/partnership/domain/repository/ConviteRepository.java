package br.com.metas.familia.partnership.domain.repository;

import br.com.metas.familia.partnership.domain.model.Convite;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConviteRepository {

    Convite salvar(Convite convite);

    Optional<Convite> buscarPorToken(String token);

    List<Convite> listarPorRemetente(UUID remetenteId);

    List<Convite> listarRecebidosPendentes(String email, String telefone);
}