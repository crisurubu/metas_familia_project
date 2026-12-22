package br.com.metas.familia.goal.domain.repository;

import br.com.metas.familia.goal.domain.model.RegistroAuditoria;

import java.util.List;
import java.util.UUID;

public interface RegistroAuditoriaRepository {
    RegistroAuditoria salvar(RegistroAuditoria registro);
    List<RegistroAuditoria> listarPorMeta(UUID metaId);
}